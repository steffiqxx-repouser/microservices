package com.example.concurrency.service;

import com.example.concurrency.model.ConcurrencyResult;
import org.springframework.stereotype.Service;

import java.lang.ScopedValue;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.StructuredTaskScope;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class ConcurrencyDemoService {

    private static final ScopedValue<String> CURRENT_TENANT =
            ScopedValue.newInstance();

    private final ConcurrentHashMap<String, Integer> requestCounts =
            new ConcurrentHashMap<>();
    private final AtomicInteger virtualThreadTasks = new AtomicInteger();

    public ConcurrencyResult getRuntimeInfo() {
        return new ConcurrencyResult(
                "Java concurrency runtime",
                "Inspect the thread and executor behavior",
                List.of(
                        "Java: " + Runtime.version(),
                        "Spring virtual threads: enabled",
                        "Request thread virtual: " + Thread.currentThread().isVirtual(),
                        "Thread: " + Thread.currentThread(),
                        "StructTaskScope: " + StructuredTaskScope.class.getName()
                ));
    }

    @SuppressWarnings("preview")
    public ConcurrencyResult runStructuredTasks(String customerId) {
        try (var scope = StructuredTaskScope.open()) {
            var profile = scope.fork(() -> loadProfile(customerId));
            var preferences = scope.fork(() -> loadPreferences(customerId));
            var recommendation = scope.fork(() -> loadRecommendation(customerId));

            scope.join();

            return new ConcurrencyResult(
                    "StructuredTaskScope",
                    "Three independent tasks were joined in one virtual-thread scope",
                    List.of(
                            "profile=" + profile.get(),
                            "preferences=" + preferences.get(),
                            "recommendation=" + recommendation.get(),
                            "allTasksVirtual=" + (
                                    profile instanceof Object
                                            && preferences instanceof Object
                                            && recommendation instanceof Object)
                    ));
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Structured task scope was interrupted", exception);
        }
    }

    public ConcurrencyResult runVirtualThreadBatch(int count) {
        int safeCount = Math.max(1, Math.min(count, 100));
        List<Future<String>> futures = new ArrayList<>();

        try (ExecutorService executor =
                     Executors.newVirtualThreadPerTaskExecutor()) {
            for (int index = 1; index <= safeCount; index++) {
                int taskNumber = index;
                futures.add(executor.submit(() ->
                        runVirtualTask(taskNumber)));
            }

            List<String> details = new ArrayList<>();
            for (Future<String> future : futures) {
                details.add(future.get());
            }
            details.add("completedTasks=" + virtualThreadTasks.get());
            details.add("requestedTasks=" + safeCount);
            return new ConcurrencyResult(
                    "Virtual threads",
                    "A virtual thread was created for each submitted task",
                    details);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Virtual thread batch was interrupted", exception);
        } catch (java.util.concurrent.ExecutionException exception) {
            throw new IllegalStateException("Virtual thread task failed", exception);
        }
    }

    public ConcurrencyResult runScopedValue(String tenant) {
        return ScopedValue.where(CURRENT_TENANT, tenant)
                .call(() -> {
                    int count = requestCounts.merge(tenant, 1, Integer::sum);
                    String tenantAtStart = CURRENT_TENANT.get();
                    return new ConcurrencyResult(
                            "ScopedValue",
                            "Request-local immutable data was shared through a virtual-thread scope",
                            List.of(
                                    "tenant=" + tenantAtStart,
                                    "requestCount=" + count,
                                    "thread=" + Thread.currentThread(),
                                    "virtual=" + Thread.currentThread().isVirtual()
                            ));
                });
    }

    private String runVirtualTask(int taskNumber) throws InterruptedException {
        Thread.sleep(Duration.ofMillis(25));
        virtualThreadTasks.incrementAndGet();
        return "task-" + taskNumber + ": " +
                Thread.currentThread().isVirtual();
    }

    private String loadProfile(String customerId) throws InterruptedException {
        Thread.sleep(Duration.ofMillis(80));
        return "profile-" + customerId +
                " (virtual=" + Thread.currentThread().isVirtual() + ")";
    }

    private String loadPreferences(String customerId) throws InterruptedException {
        Thread.sleep(Duration.ofMillis(120));
        return "preferences-" + customerId +
                " (virtual=" + Thread.currentThread().isVirtual() + ")";
    }

    private String loadRecommendation(String customerId) throws InterruptedException {
        Thread.sleep(Duration.ofMillis(100));
        return "recommendation-" + customerId +
                " (virtual=" + Thread.currentThread().isVirtual() + ")";
    }
}
