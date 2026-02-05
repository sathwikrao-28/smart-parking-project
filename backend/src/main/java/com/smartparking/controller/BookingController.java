package com.smartparking.controller;

import com.smartparking.dto.BookRequest;
import com.smartparking.dto.BookingResponse;
import com.smartparking.dto.CancelRequest;
import com.smartparking.dto.ExtendRequest;
import com.smartparking.dto.ExitRequest;
import com.smartparking.model.Booking;
import com.smartparking.service.BookingService;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class BookingController {
  private final BookingService bookingService;

  public BookingController(BookingService bookingService) {
    this.bookingService = bookingService;
  }

  @PostMapping("/book")
  public BookingResponse book(@RequestBody BookRequest request) {
    return bookingService.bookSlot(request);
  }

  @PostMapping("/cancel")
  public BookingResponse cancel(@RequestBody CancelRequest request) {
    return bookingService.cancelBooking(request, false);
  }

  @PostMapping("/extend")
  public BookingResponse extend(@RequestBody ExtendRequest request) {
    return bookingService.extendBooking(request);
  }

  @PostMapping("/exit")
  public BookingResponse exit(@RequestBody ExitRequest request) {
    return bookingService.exitBooking(request);
  }

  @GetMapping("/bookings")
  public ResponseEntity<List<BookingResponse>> activeBookings(@RequestParam Long userId) {
    List<Booking> bookings = bookingService.getActiveBookingsByUser(userId);
    List<BookingResponse> response = bookings.stream()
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
    return ResponseEntity.ok(response);
  }
}
