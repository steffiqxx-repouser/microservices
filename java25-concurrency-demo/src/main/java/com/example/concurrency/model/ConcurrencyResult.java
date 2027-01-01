package com.example.concurrency.model;

import java.util.List;

public record ConcurrencyResult(
        String feature,
        String message,
        List<String> details
) {
}
