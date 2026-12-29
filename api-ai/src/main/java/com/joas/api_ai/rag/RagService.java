package com.joas.api_ai.rag;

import com.joas.api_ai.rag.model.Source;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class RagService {

    private static final int TOP_K = 5;

    private final VectorStore vectorStore;

    public RagService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public List<Source> search(String question, UUID documentId) {
        var request = SearchRequest.builder().query(question).topK(TOP_K);
        if (documentId != null) {
            request.filterExpression(
                    new FilterExpressionBuilder().eq("document_id", documentId.toString()).build()
            );
        }
        return toSources(vectorStore.similaritySearch(request.build()));
    }

    private List<Source> toSources(List<Document> documents) {
        return documents.stream().map(this::toSource).toList();
    }

    private Source toSource(Document document) {
        var metadata = document.getMetadata();
        String text = document.getText();
        return new Source(
                (String) metadata.get("filename"),
                metadata.get("page_number") instanceof Number page ? page.intValue() : null,
                document.getScore(),
                text.length() > 200 ? text.substring(0, 200) + "..." : text
        );
    }


}
