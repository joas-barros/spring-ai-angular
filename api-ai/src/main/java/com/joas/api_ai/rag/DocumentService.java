package com.joas.api_ai.rag;

import com.joas.api_ai.rag.model.DocumentMetadata;
import com.joas.api_ai.rag.model.DocumentStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Service
public class DocumentService {

    private static final Logger log = LoggerFactory.getLogger(DocumentService.class);

    private final DocumentRepository documentRepository;
    private final VectorStore vectorStore;

    private final TokenTextSplitter splitter = TokenTextSplitter.builder()
            .withChunkSize(800)
            .withChunkOverlap(100)
            .build();

    public DocumentService(DocumentRepository documentRepository, VectorStore vectorStore) {
        this.documentRepository = documentRepository;
        this.vectorStore = vectorStore;
    }

    public DocumentMetadata ingest(MultipartFile file) {
        String filename = Objects.requireNonNullElse(file.getOriginalFilename(), "documento.pdf");

        UUID id = documentRepository.create(filename, file.getSize()); // nasce PROCESSING

        try {
            List<Document> pages = readPages(file.getResource());

            for (Document page : pages) {
                page.getMetadata().put("document_id", id.toString());
                page.getMetadata().put("filename", filename);
            }

            List<Document> chunks = splitter.apply(pages);
            if (chunks.isEmpty()) {
                throw new IllegalStateException("Nenhum texto encontrado. O PDF pode ser escaneado.");
            }

            vectorStore.add(chunks); // gera os embeddings e grava
            documentRepository.updateStatus(id, DocumentStatus.READY, null);
            log.info("Documento {} pronto: {} páginas, {} chunks", id, pages.size(), chunks.size());

        } catch (RuntimeException e) {
            log.error("Falha ao processar o documento {}", id, e);
            documentRepository.updateStatus(id, DocumentStatus.ERROR, e.getMessage());
            deleteChunks(id); // não deixa pedaços de um documento que falhou
        }

        return documentRepository.findById(id).orElseThrow();
    }

    public List<DocumentMetadata> findAll() {
        return documentRepository.findAll();
    }

    public Optional<DocumentMetadata> findById(UUID id) {
        return documentRepository.findById(id);
    }

    public boolean delete(UUID id) {
        deleteChunks(id);
        return documentRepository.deleteById(id) > 0;
    }

    private List<Document> readPages(Resource pdf) {
        var config = PdfDocumentReaderConfig.builder()
                .withPagesPerDocument(1)
                .build();
        return new PagePdfDocumentReader(pdf, config).read();
    }

    private void deleteChunks(UUID id) {
        vectorStore.delete(new FilterExpressionBuilder().eq("document_id", id.toString()).build());
    }
}
