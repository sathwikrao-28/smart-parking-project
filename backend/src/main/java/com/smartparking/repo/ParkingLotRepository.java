package com.smartparking.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import com.smartparking.model.ParkingLot;

public interface ParkingLotRepository extends JpaRepository<ParkingLot, Long> {}
