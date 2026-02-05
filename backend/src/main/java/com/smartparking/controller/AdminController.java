package com.smartparking.controller;

import com.smartparking.dto.BookingResponse;
import com.smartparking.dto.CancelRequest;
import com.smartparking.model.Booking;
import com.smartparking.model.BookingStatus;
import com.smartparking.service.BookingService;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.web.bind.annotation.*;

@RestController
public class AdminController {
  private final BookingService bookingService;

  public AdminController(BookingService bookingService) {
    this.bookingService = bookingService;
  }

  @GetMapping("/admin/bookings")
  public List<BookingResponse> allBookings() {
    return bookingService.getAllBookings().stream()
      .map(b -> new BookingResponse(
        b.getId(),
        b.getUser().getId(),
        b.getLot().getId(),
        b.getLot().getName(),
        b.getLot().getLocation(),
        b.getVehicleNumber(),
        b.getVehicleType().name(),
        b.getStatus().name(),
        b.getStartTime(),
        b.getEndTime(),
        b.getAmountPaid(),
        b.getTotalAmount(),
        b.getFineAmount(),
        b.getCancellationFee(),
        0.0
      ))
      .collect(Collectors.toList());
  }

  @PostMapping("/admin/bookings/{id}/cancel")
  public BookingResponse cancelByAdmin(@PathVariable Long id) {
    return bookingService.cancelBooking(new CancelRequest(id, null), true);
  }

  @GetMapping("/admin/revenue")
  public Map<String, Double> revenue() {
    double total = 0.0;
    for (Booking b : bookingService.getAllBookings()) {
      if (b.getStatus() == BookingStatus.ACTIVE) {
        total += b.getAmountPaid();
      } else if (b.getStatus() == BookingStatus.COMPLETED) {
        total += b.getTotalAmount() + b.getFineAmount();
      } else if (b.getStatus() == BookingStatus.CANCELLED) {
        total += b.getCancellationFee();
      }
    }
    return Map.of("totalRevenue", total);
  }
}
