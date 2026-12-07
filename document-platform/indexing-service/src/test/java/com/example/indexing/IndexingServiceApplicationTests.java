package com.example.indexing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.indexing.domain.IndexStatus;
import com.example.indexing.domain.IndexedDocument;
import com.example.indexing.infrastructure.IndexedDocumentRepository;
import com.example.indexing.infrastructure.SearchIndexClient;
import com.example.indexing.service.DocumentIndexingService;
import com.example.inbox.domain.ProcessedEvent;
import com.example.inbox.infrastructure.ProcessedEventRepository;
import com.example.messaging.event.DocumentUploadedEvent;

@ExtendWith(MockitoExtension.class)
class IndexingServiceApplicationTests {

    @Mock
    private ProcessedEventRepository processedEventRepository;
    @Mock
    private IndexedDocumentRepository indexedDocumentRepository;
    @Mock
    private SearchIndexClient searchIndexClient;

    private DocumentIndexingService service;

    @BeforeEach
    void setUp() {
        service = new DocumentIndexingService(
                processedEventRepository, indexedDocumentRepository, searchIndexClient);
    }

    @Test
    void indexPersistsDocumentBeforeAndAfterIndexingAndMarksEventProcessed() {
        UUID eventId = UUID.randomUUID();
        UUID documentId = UUID.randomUUID();
        DocumentUploadedEvent event = new DocumentUploadedEvent(
                eventId, documentId, "report.pdf", "application/pdf", "documents/report", Instant.now());
        when(processedEventRepository.existsById(eventId)).thenReturn(false);
        when(indexedDocumentRepository.findByDocumentId(documentId)).thenReturn(Optional.empty());

        service.index(event);

        ArgumentCaptor<IndexedDocument> documentCaptor = ArgumentCaptor.forClass(IndexedDocument.class);
        verify(indexedDocumentRepository, times(2)).save(documentCaptor.capture());
        IndexedDocument indexedDocument = documentCaptor.getValue();
        assertEquals(documentId, indexedDocument.getDocumentId());
        assertEquals("report.pdf", indexedDocument.getFileName());
        assertEquals("application/pdf", indexedDocument.getContentType());
        assertEquals("documents/report", indexedDocument.getStorageKey());
        assertEquals(IndexStatus.INDEXED, indexedDocument.getStatus());
        assertNotNull(indexedDocument.getIndexedAt());

        verify(searchIndexClient).index(indexedDocument);
        ArgumentCaptor<ProcessedEvent> processedCaptor = ArgumentCaptor.forClass(ProcessedEvent.class);
        verify(processedEventRepository).save(processedCaptor.capture());
        assertEquals(eventId, processedCaptor.getValue().getEventId());

        InOrder order = Mockito.inOrder(indexedDocumentRepository, searchIndexClient, processedEventRepository);
        order.verify(indexedDocumentRepository).save(indexedDocument);
        order.verify(searchIndexClient).index(indexedDocument);
        order.verify(indexedDocumentRepository).save(indexedDocument);
        order.verify(processedEventRepository).save(any(ProcessedEvent.class));
    }

    @Test
    void indexSkipsAlreadyProcessedEvent() {
        UUID eventId = UUID.randomUUID();
        DocumentUploadedEvent event = new DocumentUploadedEvent(
                eventId, UUID.randomUUID(), "report.pdf", "application/pdf", "documents/report", Instant.now());
        when(processedEventRepository.existsById(eventId)).thenReturn(true);

        service.index(event);

        verify(indexedDocumentRepository, never()).findByDocumentId(any());
        verify(indexedDocumentRepository, never()).save(any());
        verify(searchIndexClient, never()).index(any());
        verify(processedEventRepository, never()).save(any());
    }

    @Test
    void indexDoesNotMarkEventProcessedWhenSearchIndexFails() {
        UUID eventId = UUID.randomUUID();
        UUID documentId = UUID.randomUUID();
        DocumentUploadedEvent event = new DocumentUploadedEvent(
                eventId, documentId, "report.pdf", "application/pdf", "documents/report", Instant.now());
        when(processedEventRepository.existsById(eventId)).thenReturn(false);
        when(indexedDocumentRepository.findByDocumentId(documentId)).thenReturn(Optional.empty());
        Mockito.doThrow(new IllegalStateException("index unavailable"))
                .when(searchIndexClient).index(any(IndexedDocument.class));

        org.junit.jupiter.api.Assertions.assertThrows(IllegalStateException.class, () -> service.index(event));

        verify(indexedDocumentRepository).save(any(IndexedDocument.class));
        verify(processedEventRepository, never()).save(any());
    }
}
