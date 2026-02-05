package com.smartparking.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "bookings")
public class Booking {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id")
  private User user;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "lot_id")
  private ParkingLot lot;

  private String vehicleNumber;

  @Enumerated(EnumType.STRING)
  private VehicleType vehicleType;

  private LocalDateTime startTime;
  private LocalDateTime endTime;
  private double amountPaid;
  private double totalAmount;
  private double fineAmount;
  private double cancellationFee;

  @Enumerated(EnumType.STRING)
  private BookingStatus status;

  public Booking() {}

  public Long getId() { return id; }
  public User getUser() { return user; }
  public void setUser(User user) { this.user = user; }
  public ParkingLot getLot() { return lot; }
  public void setLot(ParkingLot lot) { this.lot = lot; }
  public String getVehicleNumber() { return vehicleNumber; }
  public void setVehicleNumber(String vehicleNumber) { this.vehicleNumber = vehicleNumber; }
  public VehicleType getVehicleType() { return vehicleType; }
  public void setVehicleType(VehicleType vehicleType) { this.vehicleType = vehicleType; }
  public LocalDateTime getStartTime() { return startTime; }
  public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
  public LocalDateTime getEndTime() { return endTime; }
  public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
  public double getAmountPaid() { return amountPaid; }
  public void setAmountPaid(double amountPaid) { this.amountPaid = amountPaid; }
  public double getTotalAmount() { return totalAmount; }
  public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
  public double getFineAmount() { return fineAmount; }
  public void setFineAmount(double fineAmount) { this.fineAmount = fineAmount; }
  public double getCancellationFee() { return cancellationFee; }
  public void setCancellationFee(double cancellationFee) { this.cancellationFee = cancellationFee; }
  public BookingStatus getStatus() { return status; }
  public void setStatus(BookingStatus status) { this.status = status; }
}
