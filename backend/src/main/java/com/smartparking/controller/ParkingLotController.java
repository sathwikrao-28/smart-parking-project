package com.smartparking.controller;

import com.smartparking.dto.LotRequest;
import com.smartparking.model.ParkingLot;
import com.smartparking.repo.ParkingLotRepository;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class ParkingLotController {
  private final ParkingLotRepository lotRepo;

  public ParkingLotController(ParkingLotRepository lotRepo) {
    this.lotRepo = lotRepo;
  }

  @GetMapping("/lots")
  public List<ParkingLot> getLots() {
    return lotRepo.findAll();
  }

  @GetMapping("/admin/lots")
  public List<ParkingLot> getLotsAdmin() {
    return lotRepo.findAll();
  }

  @PostMapping("/admin/lots")
  public ParkingLot createLot(@RequestBody LotRequest request) {
    ParkingLot lot = new ParkingLot(
      request.name(),
      request.location(),
      request.totalSlots2W(),
      request.totalSlots4W(),
      request.pricePerHour2W(),
      request.pricePerHour4W()
    );
    return lotRepo.save(lot);
  }

  @PutMapping("/admin/lots/{id}")
  public ResponseEntity<ParkingLot> updateLot(@PathVariable Long id, @RequestBody LotRequest request) {
    return lotRepo.findById(id)
      .map(lot -> {
        int used2W = lot.getTotalSlots2W() - lot.getAvailableSlots2W();
        int used4W = lot.getTotalSlots4W() - lot.getAvailableSlots4W();

        lot.setName(request.name());
        lot.setLocation(request.location());
        lot.setTotalSlots2W(request.totalSlots2W());
        lot.setTotalSlots4W(request.totalSlots4W());
        lot.setPricePerHour2W(request.pricePerHour2W());
        lot.setPricePerHour4W(request.pricePerHour4W());

        lot.setAvailableSlots2W(Math.max(0, request.totalSlots2W() - used2W));
        lot.setAvailableSlots4W(Math.max(0, request.totalSlots4W() - used4W));

        return ResponseEntity.ok(lotRepo.save(lot));
      })
      .orElse(ResponseEntity.notFound().build());
  }

  @DeleteMapping("/admin/lots/{id}")
  public ResponseEntity<Void> deleteLot(@PathVariable Long id) {
    if (!lotRepo.existsById(id)) {
      return ResponseEntity.notFound().build();
    }
    lotRepo.deleteById(id);
    return ResponseEntity.noContent().build();
  }
}
