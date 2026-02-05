package com.smartparking.dto;

import java.time.LocalDateTime;

public record BookingResponse(
  Long id,
  Long userId,
  Long lotId,
  String lotName,
  String location,
  String vehicleNumber,
  String vehicleType,
  String status,
  LocalDateTime startTime,
  LocalDateTime endTime,
  double amountPaid,
  double totalAmount,
  double fineAmount,
  double cancellationFee,
  double amountDue
) {}
