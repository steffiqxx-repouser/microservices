package com.example.concurrency.service;

import com.example.concurrency.model.ConcurrencyResult;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConcurrencyDemoServiceTest {

    private final ConcurrencyDemoService service =
            new ConcurrencyDemoService();

    @Test
    void structuredTasksReturnProfilePreferencesAndRecommendation() {
        ConcurrencyResult result =
                service.runStructuredTasks("customer-42");

        assertEquals("StructuredTaskScope", result.feature());
        assertEquals(4, result.details().size());
        assertTrue(result.details().get(0).contains("profile-customer-42"));
        assertTrue(result.details().get(1).contains("preferences-customer-42"));
        assertTrue(result.details().get(2).contains("recommendation-customer-42"));
    }

    @Test
    void virtualThreadBatchHonorsSafeTaskCount() {
        ConcurrencyResult result =
                service.runVirtualThreadBatch(5);

        assertEquals("Virtual threads", result.feature());
        assertTrue(result.details().stream()
                .anyMatch(detail -> detail.equals("requestedTasks=5")));
        assertEquals(7, result.details().size());
    }

    @Test
    void scopedValueKeepsTenantLocal() {
        ConcurrencyResult first = service.runScopedValue("acme");
        ConcurrencyResult second = service.runScopedValue("acme");

        assertTrue(first.details().contains("tenant=acme"));
        assertTrue(second.details().contains("tenant=acme"));
        assertTrue(second.details().contains("requestCount=2"));
    }
}
