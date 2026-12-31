package com.example.records.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.records.model.CreateRecordRequest;
import com.example.records.model.RecordItem;
import com.example.records.model.UpdateRecordRequest;
import com.example.records.service.RecordService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/records")
public class RecordController {

    private final RecordService recordService;

    public RecordController(RecordService recordService) {
        this.recordService = recordService;
    }

    @GetMapping
    public List<RecordItem> findAll() {
        return recordService.findAll();
    }

    @GetMapping("/{id}")
    public RecordItem findById(@PathVariable Long id) {
        return recordService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RecordItem create(@Valid @RequestBody CreateRecordRequest request) {
        return recordService.create(request);
    }

    @PutMapping("/{id}")
    public RecordItem update(@PathVariable Long id,
                             @Valid @RequestBody UpdateRecordRequest request) {
        return recordService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        recordService.delete(id);
    }
}
