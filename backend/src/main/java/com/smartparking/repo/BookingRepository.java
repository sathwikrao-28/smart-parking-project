package com.smartparking.repo;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.smartparking.model.Booking;
import com.smartparking.model.BookingStatus;

public interface BookingRepository extends JpaRepository<Booking, Long> {
  Optional<Booking> findByVehicleNumberAndStatus(String vehicleNumber, BookingStatus status);
  List<Booking> findByUserIdAndStatus(Long userId, BookingStatus status);
}
