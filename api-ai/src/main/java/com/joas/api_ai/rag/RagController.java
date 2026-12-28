package com.joas.api_ai.rag;

import com.joas.api_ai.rag.model.DocumentMetadata;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/rag")
public class RagController {

    private final DocumentService documentService;

    public RagController(DocumentService documentService) {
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
}
