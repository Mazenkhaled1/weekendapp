package com.weekendapp.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;

public record WeekendPlanRequest(
        @NotBlank(message = "title must not be blank") String title,
        String description,
        String location,
        LocalDate planDate) {
}
