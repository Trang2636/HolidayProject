package com.library_management_system.service.impl;

import com.library_management_system.dto.borrow.BorrowDetailResponse;
import com.library_management_system.dto.borrow.BorrowRequest;
import com.library_management_system.dto.borrow.BorrowResponse;
import com.library_management_system.dto.returnslip.ReturnRequest;
import com.library_management_system.entity.Book;
import com.library_management_system.entity.BorrowDetail;
import com.library_management_system.entity.BorrowSlip;
import com.library_management_system.entity.Fine;
import com.library_management_system.entity.Notification;
import com.library_management_system.entity.Reader;
import com.library_management_system.entity.Reservation;
import com.library_management_system.entity.ReturnSlip;
import com.library_management_system.enums.BorrowStatus;
import com.library_management_system.enums.FineStatus;
import com.library_management_system.enums.NotificationStatus;
import com.library_management_system.enums.ReservationStatus;
import com.library_management_system.enums.ReturnStatus;
import com.library_management_system.repository.BookRepository;
import com.library_management_system.repository.BorrowSlipRepository;
import com.library_management_system.repository.FineRepository;
import com.library_management_system.repository.NotificationRepository;
import com.library_management_system.repository.ReaderRepository;
import com.library_management_system.repository.ReservationRepository;
import com.library_management_system.repository.ReturnSlipRepository;
import com.library_management_system.service.CirculationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CirculationServiceImpl implements CirculationService {

    private static final BigDecimal LATE_FEE_PER_DAY = BigDecimal.valueOf(5000);

    private final BorrowSlipRepository borrowSlipRepository;
    private final ReturnSlipRepository returnSlipRepository;
    private final FineRepository fineRepository;
    private final ReservationRepository reservationRepository;
    private final NotificationRepository notificationRepository;
    private final ReaderRepository readerRepository;
    private final BookRepository bookRepository;

    @Override
    @Transactional
    public BorrowResponse createBorrow(BorrowRequest request) {
        Reader reader = readerRepository.findById(request.getReaderId())
                .orElseThrow(() -> new IllegalArgumentException("Khong tim thay doc gia"));
        if (!request.getDueDate().isAfter(request.getBorrowDate())) {
            throw new IllegalArgumentException("Han tra phai sau ngay muon");
        }

        BorrowSlip slip = BorrowSlip.builder()
                .reader(reader)
                .borrowDate(request.getBorrowDate())
                .dueDate(request.getDueDate())
                .status(BorrowStatus.BORROWED)
                .build();

        for (Long bookId : request.getBookIds()) {
            Book book = bookRepository.findById(bookId)
                    .orElseThrow(() -> new IllegalArgumentException("Khong tim thay sach ID: " + bookId));
            if (book.getAvailableQuantity() == null || book.getAvailableQuantity() <= 0) {
                throw new IllegalArgumentException("Sach \"" + book.getTitle() + "\" da het hang");
            }
            book.setAvailableQuantity(book.getAvailableQuantity() - 1);
            BorrowDetail detail = BorrowDetail.builder()
                    .borrowSlip(slip)
                    .book(book)
                    .returnStatus(null)
                    .build();
            slip.getBorrowDetails().add(detail);
        }

        return mapBorrow(borrowSlipRepository.save(slip));
    }

    @Override
    @Transactional
    public BorrowResponse extendBorrow(Long id, int days) {
        BorrowSlip slip = findBorrow(id);
        if (slip.getStatus() == BorrowStatus.RETURNED) {
            throw new IllegalArgumentException("Phieu da tra, khong the gia han");
        }
        slip.setDueDate(slip.getDueDate().plusDays(Math.max(days, 1)));
        return mapBorrow(borrowSlipRepository.save(slip));
    }

    @Override
    @Transactional
    public ReturnSlip returnBooks(ReturnRequest request) {
        if (returnSlipRepository.existsByBorrowSlipId(request.getBorrowId())) {
            throw new IllegalArgumentException("Phieu muon nay da duoc tra");
        }
        BorrowSlip slip = findBorrow(request.getBorrowId());
        ReturnStatus status = request.getStatus();

        for (BorrowDetail detail : slip.getBorrowDetails()) {
            if (detail.getReturnStatus() == null) {
                detail.setReturnStatus(status);
                Book book = detail.getBook();
                book.setAvailableQuantity(book.getAvailableQuantity() + 1);
            }
        }

        BigDecimal fineAmount = calculateFine(slip, request);
        slip.setStatus(BorrowStatus.RETURNED);

        ReturnSlip returnSlip = ReturnSlip.builder()
                .borrowSlip(slip)
                .returnDate(request.getReturnDate())
                .status(status)
                .fineAmount(fineAmount)
                .build();

        if (fineAmount.compareTo(BigDecimal.ZERO) > 0) {
            Fine fine = Fine.builder()
                    .borrowSlip(slip)
                    .reason(buildFineReason(slip, request))
                    .amount(fineAmount)
                    .paymentStatus(FineStatus.UNPAID)
                    .build();
            slip.getFines().add(fine);
        }

        return returnSlipRepository.save(returnSlip);
    }

    @Override
    @Transactional
    public Reservation createReservation(Long readerId, Long bookId) {
        if (reservationRepository.existsByReaderIdAndBookIdAndStatus(readerId, bookId, ReservationStatus.PENDING)) {
            throw new IllegalArgumentException("Doc gia da dat truoc sach nay");
        }
        Reader reader = readerRepository.findById(readerId)
                .orElseThrow(() -> new IllegalArgumentException("Khong tim thay doc gia"));
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new IllegalArgumentException("Khong tim thay sach"));
        Reservation reservation = Reservation.builder()
                .reader(reader)
                .book(book)
                .reservationDate(LocalDate.now())
                .status(ReservationStatus.PENDING)
                .build();
        return reservationRepository.save(reservation);
    }

    @Override
    @Transactional
    public Reservation updateReservationStatus(Long id, String status) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Khong tim thay phieu dat truoc"));
        reservation.setStatus(ReservationStatus.valueOf(status));
        return reservationRepository.save(reservation);
    }

    @Override
    @Transactional
    public Fine markFinePaid(Long id) {
        Fine fine = fineRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Khong tim thay tien phat"));
        fine.setPaymentStatus(FineStatus.PAID);
        return fineRepository.save(fine);
    }

    @Override
    @Transactional
    public Fine waiveFine(Long id) {
        Fine fine = fineRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Khong tim thay tien phat"));
        fine.setPaymentStatus(FineStatus.PAID);
        fine.setReason(fine.getReason() + " (mien phi)");
        return fineRepository.save(fine);
    }

    @Override
    @Transactional
    public Notification markNotificationRead(Long id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Khong tim thay thong bao"));
        notification.setStatus(NotificationStatus.READ);
        return notificationRepository.save(notification);
    }

    @Override
    public List<BorrowResponse> recentBorrows(int limit) {
        return borrowSlipRepository.findByOrderByCreatedAtDesc(PageRequest.of(0, Math.max(limit, 1)))
                .stream()
                .map(this::mapBorrow)
                .toList();
    }

    @Override
    public Map<String, Object> dashboardStats() {
        LocalDate today = LocalDate.now();
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalBooks", bookRepository.count());
        stats.put("totalReaders", readerRepository.count());
        stats.put("borrowedToday", borrowSlipRepository.countByBorrowDate(today));
        stats.put("returnedToday", returnSlipRepository.countByReturnDate(today));
        stats.put("overdueCount", borrowSlipRepository.countByStatus(BorrowStatus.OVERDUE));
        stats.put("unpaidFines", fineRepository.countByPaymentStatus(FineStatus.UNPAID));
        return stats;
    }

    private BorrowSlip findBorrow(Long id) {
        return borrowSlipRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Khong tim thay phieu muon"));
    }

    private BigDecimal calculateFine(BorrowSlip slip, ReturnRequest request) {
        BigDecimal fine = request.getFineAmount() == null ? BigDecimal.ZERO : request.getFineAmount();
        long lateDays = ChronoUnit.DAYS.between(slip.getDueDate(), request.getReturnDate());
        if (lateDays > 0) {
            fine = fine.add(LATE_FEE_PER_DAY.multiply(BigDecimal.valueOf(lateDays)));
        }
        if (request.getStatus() == ReturnStatus.DAMAGED) {
            fine = fine.add(BigDecimal.valueOf(50000));
        }
        if (request.getStatus() == ReturnStatus.LOST) {
            fine = fine.add(BigDecimal.valueOf(100000));
        }
        return fine;
    }

    private String buildFineReason(BorrowSlip slip, ReturnRequest request) {
        StringBuilder reason = new StringBuilder("Phieu muon #").append(slip.getId());
        long lateDays = ChronoUnit.DAYS.between(slip.getDueDate(), request.getReturnDate());
        if (lateDays > 0) {
            reason.append(" qua han ").append(lateDays).append(" ngay");
        }
        if (request.getStatus() == ReturnStatus.DAMAGED || request.getStatus() == ReturnStatus.LOST) {
            reason.append(" - tinh trang: ").append(request.getStatus());
        }
        return reason.toString();
    }

    private BorrowResponse mapBorrow(BorrowSlip slip) {
        return BorrowResponse.builder()
                .id(slip.getId())
                .readerId(slip.getReader().getId())
                .readerName(slip.getReader().getFullName())
                .borrowDate(slip.getBorrowDate())
                .dueDate(slip.getDueDate())
                .status(slip.getStatus())
                .borrowDetails(slip.getBorrowDetails().stream().map(this::mapDetail).toList())
                .createdAt(slip.getCreatedAt())
                .updatedAt(slip.getUpdatedAt())
                .build();
    }

    private BorrowDetailResponse mapDetail(BorrowDetail detail) {
        return BorrowDetailResponse.builder()
                .id(detail.getId())
                .bookId(detail.getBook().getId())
                .bookTitle(detail.getBook().getTitle())
                .bookIsbn(detail.getBook().getIsbn())
                .returnStatus(detail.getReturnStatus())
                .build();
    }
}
