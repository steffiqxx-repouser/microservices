package com.example.records.service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;

import com.example.records.model.CreateRecordRequest;
import com.example.records.model.RecordItem;
import com.example.records.model.UpdateRecordRequest;

@Service
public class RecordService {

    private final Map<Long, RecordItem> records = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    public RecordService() {
        records.put(1L, new RecordItem(1L, "Redis cache example", "This record is stored in memory"));
        sequence.set(1);
    }

    @Cacheable(cacheNames = "records", key = "#id")
    public RecordItem findById(Long id) {
        return records.get(id);
    }

    @org.springframework.cache.annotation.Cacheable(cacheNames = "recordList")
    public List<RecordItem> findAll() {
        return records.values().stream().sorted((left, right) -> Long.compare(left.id(), right.id())).toList();
    }

    @CacheEvict(cacheNames = "recordList", allEntries = true)
    public RecordItem create(CreateRecordRequest request) {
        long id = sequence.incrementAndGet();
        RecordItem record = new RecordItem(id, request.title(), request.description());
        records.put(id, record);
        return record;
    }

    @CachePut(cacheNames = "records", key = "#id")
    @CacheEvict(cacheNames = "recordList", allEntries = true)
    public RecordItem update(Long id, UpdateRecordRequest request) {
        RecordItem record = new RecordItem(id, request.title(), request.description());
        records.put(id, record);
        return record;
    }

    @Caching(evict = {
            @CacheEvict(cacheNames = "records", key = "#id"),
            @CacheEvict(cacheNames = "recordList", allEntries = true)
    })
    public void delete(Long id) {
        records.remove(id);
    }
}
