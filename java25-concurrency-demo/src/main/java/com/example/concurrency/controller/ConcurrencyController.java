package com.example.concurrency.controller;

import com.example.concurrency.model.ConcurrencyResult;
import com.example.concurrency.service.ConcurrencyDemoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/concurrency")
public class ConcurrencyController {

    private final ConcurrencyDemoService service;

    public ConcurrencyController(ConcurrencyDemoService service) {
        this.service = service;
    }

    @GetMapping("/info")
    public ConcurrencyResult info() {
        return service.getRuntimeInfo();
    }

    @GetMapping("/structured/{customerId}")
    public ConcurrencyResult structured(@PathVariable String customerId) {
        return service.runStructuredTasks(customerId);
    }

    @GetMapping("/virtual")
    public ConcurrencyResult virtual(
            @RequestParam(defaultValue = "10") int count) {
        return service.runVirtualThreadBatch(count);
    }

    @GetMapping("/scoped/{tenant}")
    public ConcurrencyResult scoped(@PathVariable String tenant) {
        return service.runScopedValue(tenant);
    }
}
