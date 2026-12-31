package com.example.records.model;

import java.io.Serializable;

public record RecordItem(Long id, String title, String description) implements Serializable {
}
