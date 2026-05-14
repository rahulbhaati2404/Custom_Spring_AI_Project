package com.example.ollama_project.dto;

import java.time.LocalDate;

public record FlightBooking(
        String origin,
        String destination,
        LocalDate departureDate,
        String airline,
        String seatPreference,
        String bookingStatus
) {}
