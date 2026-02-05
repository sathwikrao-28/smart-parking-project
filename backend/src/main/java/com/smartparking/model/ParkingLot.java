package com.smartparking.model;

import jakarta.persistence.*;

@Entity
@Table(name = "parking_lots")
public class ParkingLot {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String name;
  private String location;
  private int totalSlots2W;
  private int totalSlots4W;
  private int availableSlots2W;
  private int availableSlots4W;
  private double pricePerHour2W;
  private double pricePerHour4W;

  public ParkingLot() {}

  public ParkingLot(String name, String location, int totalSlots2W, int totalSlots4W, double pricePerHour2W, double pricePerHour4W) {
    this.name = name;
    this.location = location;
    this.totalSlots2W = totalSlots2W;
    this.totalSlots4W = totalSlots4W;
    this.availableSlots2W = totalSlots2W;
    this.availableSlots4W = totalSlots4W;
    this.pricePerHour2W = pricePerHour2W;
    this.pricePerHour4W = pricePerHour4W;
  }

  public Long getId() { return id; }
  public String getName() { return name; }
  public void setName(String name) { this.name = name; }
  public String getLocation() { return location; }
  public void setLocation(String location) { this.location = location; }
  public int getTotalSlots2W() { return totalSlots2W; }
  public void setTotalSlots2W(int totalSlots2W) { this.totalSlots2W = totalSlots2W; }
  public int getTotalSlots4W() { return totalSlots4W; }
  public void setTotalSlots4W(int totalSlots4W) { this.totalSlots4W = totalSlots4W; }
  public int getAvailableSlots2W() { return availableSlots2W; }
  public void setAvailableSlots2W(int availableSlots2W) { this.availableSlots2W = availableSlots2W; }
  public int getAvailableSlots4W() { return availableSlots4W; }
  public void setAvailableSlots4W(int availableSlots4W) { this.availableSlots4W = availableSlots4W; }
  public double getPricePerHour2W() { return pricePerHour2W; }
  public void setPricePerHour2W(double pricePerHour2W) { this.pricePerHour2W = pricePerHour2W; }
  public double getPricePerHour4W() { return pricePerHour4W; }
  public void setPricePerHour4W(double pricePerHour4W) { this.pricePerHour4W = pricePerHour4W; }
}
