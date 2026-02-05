package com.smartparking.dto;

public record LotRequest(
  String name,
  String location,
  int totalSlots2W,
  int totalSlots4W,
  double pricePerHour2W,
  double pricePerHour4W
) {}
