package com.example.records.model;

import jakarta.validation.constraints.NotBlank;

public record UpdateRecordRequest(
        @NotBlank String title,
        @NotBlank String description) {
}
