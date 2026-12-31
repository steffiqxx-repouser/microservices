package com.example.records.model;

import jakarta.validation.constraints.NotBlank;

public record CreateRecordRequest(
        @NotBlank String title,
        @NotBlank String description) {
}
