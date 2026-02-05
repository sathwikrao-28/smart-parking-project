package com.smartparking.dto;

public record BookRequest(Long userId, Long lotId, String vehicleNumber, String vehicleType, int hours) {}
