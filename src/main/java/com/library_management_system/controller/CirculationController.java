package com.library_management_system.controller;

import com.library_management_system.dto.borrow.BorrowRequest;
import com.library_management_system.dto.returnslip.ReturnRequest;
import com.library_management_system.entity.Notification;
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
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class CirculationController {

    private final CirculationService circulationService;
    private final BorrowSlipRepository borrowSlipRepository;
    private final ReturnSlipRepository returnSlipRepository;
    private final ReservationRepository reservationRepository;
    private final FineRepository fineRepository;
    private final NotificationRepository notificationRepository;
    private final ReaderRepository readerRepository;
    private final BookRepository bookRepository;

    @GetMapping("/borrow")
    public String borrowList(Model model) {
        model.addAttribute("currentPage", "borrow");
        model.addAttribute("borrows", borrowSlipRepository.findAll());
        return "circulation/borrow-list";
    }

    @GetMapping("/borrow/{id}")
    public String borrowDetail(@PathVariable Long id, Model model) {
        model.addAttribute("currentPage", "borrow");
        model.addAttribute("borrow", borrowSlipRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Khong tim thay phieu muon")));
        return "circulation/borrow-detail";
    }

    @GetMapping("/borrow/new")
    public String borrowForm(Model model) {
        model.addAttribute("currentPage", "borrow");
        model.addAttribute("readers", readerRepository.findAll());
        model.addAttribute("books", bookRepository.findAll());
        return "circulation/borrow-form";
    }

    @PostMapping("/borrow/save")
    public String saveBorrow(@RequestParam Long readerId,
                             @RequestParam LocalDate borrowDate,
                             @RequestParam LocalDate dueDate,
                             @RequestParam List<Long> bookIds,
                             RedirectAttributes redirectAttributes) {
        BorrowRequest request = new BorrowRequest();
        request.setReaderId(readerId);
        request.setBorrowDate(borrowDate);
        request.setDueDate(dueDate);
        request.setBookIds(bookIds);
        circulationService.createBorrow(request);
        redirectAttributes.addFlashAttribute("successMessage", "Muon sach thanh cong");
        return "redirect:/borrow";
    }

    @PostMapping("/borrow/extend/{id}")
    public String extendBorrow(@PathVariable Long id, @RequestParam(defaultValue = "7") int days,
                               RedirectAttributes redirectAttributes) {
        circulationService.extendBorrow(id, days);
        redirectAttributes.addFlashAttribute("successMessage", "Gia han thanh cong");
        return "redirect:/borrow";
    }

    @GetMapping("/returnslip")
    public String returnList(Model model) {
        model.addAttribute("currentPage", "return");
        model.addAttribute("returns", returnSlipRepository.findAll());
        return "circulation/return-list";
    }

    @GetMapping("/returnslip/new")
    public String returnForm(Model model) {
        model.addAttribute("currentPage", "return");
        model.addAttribute("borrows", borrowSlipRepository.findAll());
        model.addAttribute("returnStatuses", ReturnStatus.values());
        return "circulation/return-form";
    }

    @PostMapping("/returnslip/save")
    public String saveReturn(ReturnRequest request, RedirectAttributes redirectAttributes) {
        circulationService.returnBooks(request);
        redirectAttributes.addFlashAttribute("successMessage", "Tra sach thanh cong");
        return "redirect:/returnslip";
    }

    @GetMapping("/reservation")
    public String reservations(Model model) {
        model.addAttribute("currentPage", "reservation");
        model.addAttribute("reservations", reservationRepository.findAll());
        model.addAttribute("readers", readerRepository.findAll());
        model.addAttribute("books", bookRepository.findAll());
        model.addAttribute("statuses", ReservationStatus.values());
        return "circulation/reservations";
    }

    @PostMapping("/reservation/save")
    public String saveReservation(@RequestParam Long readerId, @RequestParam Long bookId,
                                  RedirectAttributes redirectAttributes) {
        circulationService.createReservation(readerId, bookId);
        redirectAttributes.addFlashAttribute("successMessage", "Dat truoc thanh cong");
        return "redirect:/reservation";
    }

    @PostMapping("/reservation/status/{id}")
    public String reservationStatus(@PathVariable Long id, @RequestParam String status,
                                    RedirectAttributes redirectAttributes) {
        circulationService.updateReservationStatus(id, status);
        redirectAttributes.addFlashAttribute("successMessage", "Cap nhat dat truoc thanh cong");
        return "redirect:/reservation";
    }

    @GetMapping("/fine")
    public String fines(Model model) {
        model.addAttribute("currentPage", "fine");
        model.addAttribute("fines", fineRepository.findAll());
        return "circulation/fines";
    }

    @PostMapping("/fine/pay/{id}")
    public String payFine(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        circulationService.markFinePaid(id);
        redirectAttributes.addFlashAttribute("successMessage", "Da ghi nhan nop phat");
        return "redirect:/fine";
    }

    @PostMapping("/fine/waive/{id}")
    public String waiveFine(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        circulationService.waiveFine(id);
        redirectAttributes.addFlashAttribute("successMessage", "Da mien tien phat");
        return "redirect:/fine";
    }

    @GetMapping("/notifications")
    public String notifications(Model model) {
        model.addAttribute("currentPage", "notifications");
        model.addAttribute("notifications", notificationRepository.findAll());
        return "notifications/list";
    }

    @PostMapping("/notifications/save")
    public String saveNotification(@RequestParam String title,
                                   @RequestParam String content,
                                   @RequestParam String receiver,
                                   RedirectAttributes redirectAttributes) {
        notificationRepository.save(Notification.builder()
                .title(title)
                .content(content)
                .receiver(receiver)
                .sendDate(LocalDateTime.now())
                .status(NotificationStatus.UNREAD)
                .build());
        redirectAttributes.addFlashAttribute("successMessage", "Gui thong bao thanh cong");
        return "redirect:/notifications";
    }

    @PostMapping("/notifications/read/{id}")
    public String readNotification(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        circulationService.markNotificationRead(id);
        redirectAttributes.addFlashAttribute("successMessage", "Da danh dau da doc");
        return "redirect:/notifications";
    }

    @GetMapping("/statistics")
    public String statistics(Model model) {
        model.addAttribute("currentPage", "statistics");
        model.addAttribute("stats", circulationService.dashboardStats());
        model.addAttribute("recentBorrows", circulationService.recentBorrows(10));
        return "statistics/index";
    }
}
