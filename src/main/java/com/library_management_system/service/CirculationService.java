package com.library_management_system.service;

import com.library_management_system.dto.borrow.BorrowRequest;
import com.library_management_system.dto.borrow.BorrowResponse;
import com.library_management_system.dto.returnslip.ReturnRequest;
import com.library_management_system.entity.Fine;
import com.library_management_system.entity.Notification;
import com.library_management_system.entity.Reservation;
import com.library_management_system.entity.ReturnSlip;

import java.util.List;
import java.util.Map;

public interface CirculationService {

    BorrowResponse createBorrow(BorrowRequest request);

    BorrowResponse extendBorrow(Long id, int days);

    ReturnSlip returnBooks(ReturnRequest request);

    Reservation createReservation(Long readerId, Long bookId);

    Reservation updateReservationStatus(Long id, String status);

    Fine markFinePaid(Long id);

    Fine waiveFine(Long id);

    Notification markNotificationRead(Long id);

    List<BorrowResponse> recentBorrows(int limit);

    Map<String, Object> dashboardStats();
}
