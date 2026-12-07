package com.example.document;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.document.api.DocumentUploaded;
import com.example.document.domain.Document;
import com.example.document.repository.DocumentRepository;
import com.example.outbox.domain.OutboxEvent;
import com.example.outbox.infrastructure.OutboxEventRepository;

import tools.jackson.databind.ObjectMapper;

@ExtendWith(MockitoExtension.class)
class DocumentServiceApplicationTests {

    @Mock
    private DocumentRepository documentRepository;
    @Mock
    private OutboxEventRepository outboxRepository;
    @Mock
    private ObjectMapper objectMapper;

    private DocumentService service;

    @BeforeEach
    void setUp() {
        service = new DocumentService(documentRepository, outboxRepository, objectMapper);
    }

    @Test
    void uploadSavesDocumentAndCorrespondingOutboxEvent() throws Exception {
        when(objectMapper.writeValueAsString(any(DocumentUploaded.class)))
                .thenReturn("{\"eventType\":\"DocumentUploaded\"}");

        UUID documentId = service.upload("report.pdf", "documents/report-key");

        ArgumentCaptor<Document> documentCaptor = ArgumentCaptor.forClass(Document.class);
        verify(documentRepository).save(documentCaptor.capture());
        Document savedDocument = documentCaptor.getValue();
        assertEquals(documentId, savedDocument.getId());
        assertEquals("report.pdf", savedDocument.getFilename());
        assertEquals("documents/report-key", savedDocument.getStorageKey());
        assertNotNull(savedDocument.getCreatedAt());

        ArgumentCaptor<DocumentUploaded> eventCaptor = ArgumentCaptor.forClass(DocumentUploaded.class);
        verify(objectMapper).writeValueAsString(eventCaptor.capture());
        DocumentUploaded event = eventCaptor.getValue();
        assertEquals(documentId, event.documentId());
        assertEquals("report.pdf", event.filename());
        assertEquals("documents/report-key", event.storageKey());
        assertNotNull(event.eventId());
        assertNotNull(event.occurredAt());

        ArgumentCaptor<OutboxEvent> outboxCaptor = ArgumentCaptor.forClass(OutboxEvent.class);
        verify(outboxRepository).save(outboxCaptor.capture());
        OutboxEvent outbox = outboxCaptor.getValue();
        assertEquals(event.eventId(), outbox.getId());
        assertEquals("Document", outbox.getAggregateType());
        assertEquals(documentId, outbox.getAggregateId());
        assertEquals("DocumentUploaded", outbox.getEventType());
        assertEquals("{\"eventType\":\"DocumentUploaded\"}", outbox.getPayload());
        assertNotNull(outbox.getCreatedAt());
    }

    @Test
    void uploadDoesNotSaveOutboxWhenEventSerializationFails() throws Exception {
        when(objectMapper.writeValueAsString(any(DocumentUploaded.class)))
                .thenThrow(new IllegalStateException("serialization failed"));

        org.junit.jupiter.api.Assertions.assertThrows(
                IllegalStateException.class,
                () -> service.upload("report.pdf", "documents/report-key"));

        verify(documentRepository).save(any(Document.class));
        verify(outboxRepository, never()).save(any(OutboxEvent.class));
    }
}
