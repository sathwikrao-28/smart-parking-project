package com.smartparking.service;

import com.smartparking.dto.BookRequest;
import com.smartparking.dto.BookingResponse;
import com.smartparking.dto.CancelRequest;
import com.smartparking.dto.ExtendRequest;
import com.smartparking.dto.ExitRequest;
import com.smartparking.model.Booking;
import com.smartparking.model.BookingStatus;
import com.smartparking.model.ParkingLot;
import com.smartparking.model.User;
import com.smartparking.model.VehicleType;
import com.smartparking.repo.BookingRepository;
import com.smartparking.repo.ParkingLotRepository;
import com.smartparking.repo.UserRepository;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookingService {
  private static final int GRACE_MINUTES = 10;
  private static final double FINE_2W = 40.0;
  private static final double FINE_4W = 60.0;
  private static final double CANCEL_2W = 20.0;
  private static final double CANCEL_4W = 30.0;

  private final BookingRepository bookingRepo;
  private final UserRepository userRepo;
  private final ParkingLotRepository lotRepo;

  public BookingService(BookingRepository bookingRepo, UserRepository userRepo, ParkingLotRepository lotRepo) {
    this.bookingRepo = bookingRepo;
    this.userRepo = userRepo;
    this.lotRepo = lotRepo;
  }

  public List<Booking> getAllBookings() {
    return bookingRepo.findAll();
  }

  public List<Booking> getActiveBookingsByUser(Long userId) {
    return bookingRepo.findByUserIdAndStatus(userId, BookingStatus.ACTIVE);
  }

  @Transactional
  public BookingResponse bookSlot(BookRequest request) {
    User user = userRepo.findById(request.userId())
      .orElseThrow(() -> new IllegalArgumentException("User not found"));
    ParkingLot lot = lotRepo.findById(request.lotId())
      .orElseThrow(() -> new IllegalArgumentException("Lot not found"));

    if (request.vehicleNumber() == null || request.vehicleNumber().isBlank()) {
      throw new IllegalArgumentException("Vehicle number required");
    }
    if (request.hours() <= 0) {
      throw new IllegalArgumentException("Hours must be positive");
    }

    VehicleType type = VehicleType.valueOf(request.vehicleType());
    Optional<Booking> existing = bookingRepo.findByVehicleNumberAndStatus(request.vehicleNumber(), BookingStatus.ACTIVE);
    if (existing.isPresent()) {
      throw new IllegalStateException("Vehicle already has an active booking");
    }

    if (type == VehicleType.TWO_WHEELER && lot.getAvailableSlots2W() <= 0) {
      throw new IllegalStateException("No 2W slots available");
    }
    if (type == VehicleType.FOUR_WHEELER && lot.getAvailableSlots4W() <= 0) {
      throw new IllegalStateException("No 4W slots available");
    }

    double rate = type == VehicleType.TWO_WHEELER ? lot.getPricePerHour2W() : lot.getPricePerHour4W();
    double totalAmount = rate * request.hours();
    double advance = totalAmount * 0.5;

    Booking booking = new Booking();
    booking.setUser(user);
    booking.setLot(lot);
    booking.setVehicleNumber(request.vehicleNumber().toUpperCase());
    booking.setVehicleType(type);
    booking.setStartTime(LocalDateTime.now());
    booking.setEndTime(LocalDateTime.now().plusHours(request.hours()));
    booking.setAmountPaid(advance);
    booking.setTotalAmount(totalAmount);
    booking.setFineAmount(0.0);
    booking.setCancellationFee(0.0);
    booking.setStatus(BookingStatus.ACTIVE);

    if (type == VehicleType.TWO_WHEELER) {
      lot.setAvailableSlots2W(lot.getAvailableSlots2W() - 1);
    } else {
      lot.setAvailableSlots4W(lot.getAvailableSlots4W() - 1);
    }

    Booking saved = bookingRepo.save(booking);
    lotRepo.save(lot);

    return toResponse(saved, 0.0);
  }

  @Transactional
  public BookingResponse cancelBooking(CancelRequest request, boolean adminOverride) {
    Booking booking = bookingRepo.findById(request.bookingId())
      .orElseThrow(() -> new IllegalArgumentException("Booking not found"));
    if (booking.getStatus() != BookingStatus.ACTIVE) {
      throw new IllegalStateException("Booking not active");
    }

    if (!adminOverride && request.userId() != null) {
      if (!booking.getUser().getId().equals(request.userId())) {
        throw new IllegalStateException("Unauthorized cancellation");
      }
    }

    double fee = booking.getVehicleType() == VehicleType.TWO_WHEELER ? CANCEL_2W : CANCEL_4W;
    booking.setCancellationFee(fee);
    booking.setStatus(BookingStatus.CANCELLED);

    ParkingLot lot = booking.getLot();
    if (booking.getVehicleType() == VehicleType.TWO_WHEELER) {
      lot.setAvailableSlots2W(lot.getAvailableSlots2W() + 1);
    } else {
      lot.setAvailableSlots4W(lot.getAvailableSlots4W() + 1);
    }

    Booking saved = bookingRepo.save(booking);
    lotRepo.save(lot);

    return toResponse(saved, 0.0);
  }

  @Transactional
  public BookingResponse extendBooking(ExtendRequest request) {
    Booking booking = bookingRepo.findById(request.bookingId())
      .orElseThrow(() -> new IllegalArgumentException("Booking not found"));
    if (booking.getStatus() != BookingStatus.ACTIVE) {
      throw new IllegalStateException("Booking not active");
    }

    int extraMinutes = request.extraMinutes() <= 0 ? 30 : request.extraMinutes();
    booking.setEndTime(booking.getEndTime().plusMinutes(extraMinutes));

    ParkingLot lot = booking.getLot();
    double rate = booking.getVehicleType() == VehicleType.TWO_WHEELER ? lot.getPricePerHour2W() : lot.getPricePerHour4W();
    double extraCost = rate * (extraMinutes / 60.0);
    booking.setTotalAmount(booking.getTotalAmount() + extraCost);

    Booking saved = bookingRepo.save(booking);
    return toResponse(saved, extraCost);
  }

  @Transactional
  public BookingResponse exitBooking(ExitRequest request) {
    Booking booking = bookingRepo.findById(request.bookingId())
      .orElseThrow(() -> new IllegalArgumentException("Booking not found"));
    if (booking.getStatus() != BookingStatus.ACTIVE) {
      throw new IllegalStateException("Booking not active");
    }

    LocalDateTime now = LocalDateTime.now();
    LocalDateTime graceEnd = booking.getEndTime().plusMinutes(GRACE_MINUTES);
    double fine = 0.0;

    if (now.isAfter(graceEnd)) {
      long overMinutes = Duration.between(graceEnd, now).toMinutes();
      long blocks = (long) Math.ceil(overMinutes / 30.0);
      fine = blocks * (booking.getVehicleType() == VehicleType.TWO_WHEELER ? FINE_2W : FINE_4W);
    }

    booking.setFineAmount(fine);
    booking.setStatus(BookingStatus.COMPLETED);

    ParkingLot lot = booking.getLot();
    if (booking.getVehicleType() == VehicleType.TWO_WHEELER) {
      lot.setAvailableSlots2W(lot.getAvailableSlots2W() + 1);
    } else {
      lot.setAvailableSlots4W(lot.getAvailableSlots4W() + 1);
    }

    Booking saved = bookingRepo.save(booking);
    lotRepo.save(lot);

    double amountDue = booking.getTotalAmount() + fine - booking.getAmountPaid();
    return toResponse(saved, amountDue);
  }

  private BookingResponse toResponse(Booking booking, double amountDue) {
    return new BookingResponse(
      booking.getId(),
      booking.getUser().getId(),
      booking.getLot().getId(),
      booking.getLot().getName(),
      booking.getLot().getLocation(),
      booking.getVehicleNumber(),
      booking.getVehicleType().name(),
      booking.getStatus().name(),
      booking.getStartTime(),
      booking.getEndTime(),
      booking.getAmountPaid(),
      booking.getTotalAmount(),
      booking.getFineAmount(),
      booking.getCancellationFee(),
      amountDue
    );
  }
}
