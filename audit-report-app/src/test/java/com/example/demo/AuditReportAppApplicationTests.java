package com.example.demo;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.demo.model.AuditReport;
import com.example.demo.repository.AuditRepository;
import com.example.demo.service.AuditReportService;

@ExtendWith(MockitoExtension.class)
class AuditReportAppApplicationTests {

    @Mock
    private AuditRepository repository;

    @InjectMocks
    private AuditReportService service;

    @Test
    void getAllReportsReturnsReportsInRepositoryOrder() {
        List<AuditReport> reports = List.of(new AuditReport(), new AuditReport());
        when(repository.findAllByOrderByReportDateDesc()).thenReturn(reports);

        assertSame(reports, service.getAllReports());
        verify(repository).findAllByOrderByReportDateDesc();
    }
}
