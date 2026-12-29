package com.joas.api_ai.rag;

import com.joas.api_ai.rag.model.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/rag")
public class RagController {

    private final DocumentService documentService;
    private final RagService ragService;

    public RagController(DocumentService documentService, RagService ragService) {
        this.ragService = ragService;
        this.documentService = documentService;
    }

    @PostMapping("/upload")
    @ResponseStatus(HttpStatus.CREATED)
    DocumentMetadata upload(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty() || !MediaType.APPLICATION_PDF_VALUE.equals(file.getContentType())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Envie um arquivo PDF.");
        }
        return documentService.ingest(file);
    }

    @GetMapping("/documents")
    List<DocumentMetadata> listDocuments() {
        return documentService.findAll();
    }

    @GetMapping("/documents/{id}")
    ResponseEntity<DocumentMetadata> getDocument(@PathVariable UUID id) {
        return ResponseEntity.of(documentService.findById(id));
    }

    @DeleteMapping("/documents/{id}")
    ResponseEntity<Void> deleteDocument(@PathVariable UUID id) {
        return documentService.delete(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @PostMapping("/search")
    List<Source> search(@RequestBody RagRequest request) {
        return ragService.search(request.question(), request.documentId());
    }

    @PostMapping("/ask")
    RagResponse ask(@RequestBody RagRequest request) {
        return ragService.ask(request.question(), request.documentId());
    }

    @PostMapping(value = "/ask/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    Flux<ServerSentEvent<RagStreamEvent>> askStream(@RequestBody RagRequest request) {
        return ragService.askStream(request.question(), request.documentId())
                .map(event -> ServerSentEvent.builder(event).event(event.type()).build());
    }
}
