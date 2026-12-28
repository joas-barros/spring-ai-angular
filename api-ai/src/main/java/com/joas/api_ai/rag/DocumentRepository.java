package com.joas.api_ai.rag;

import com.joas.api_ai.rag.model.DocumentMetadata;
import com.joas.api_ai.rag.model.DocumentStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class DocumentRepository {

    private static final RowMapper<DocumentMetadata> ROW_MAPPER = (rs, rowNum) -> new DocumentMetadata(
            rs.getObject("id", UUID.class),
            rs.getString("filename"),
            rs.getLong("file_size"),
            DocumentStatus.valueOf(rs.getString("status")),
            rs.getString("error_message"),
            rs.getObject("upload_date", LocalDateTime.class)
    );

    private final JdbcTemplate jdbcTemplate;

    public DocumentRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public UUID create(String filename, long fileSize) {
        final String sql = "INSERT INTO documents (filename, file_size) VALUES (?, ?) RETURNING id";
        return jdbcTemplate.queryForObject(sql, UUID.class, filename, fileSize);
    }

    public void updateStatus(UUID id, DocumentStatus status, String errorMessage) {
        final String sql = "UPDATE documents SET status = ?, error_message = ? WHERE id = ?";
        jdbcTemplate.update(sql, status.name(), errorMessage, id);
    }

    public List<DocumentMetadata> findAll() {
        return jdbcTemplate.query("SELECT * FROM documents ORDER BY upload_date DESC", ROW_MAPPER);
    }

    public Optional<DocumentMetadata> findById(UUID id) {
        return jdbcTemplate.query("SELECT * FROM documents WHERE id = ?", ROW_MAPPER, id)
                .stream()
                .findFirst();
    }

    public int deleteById(UUID id) {
        return jdbcTemplate.update("DELETE FROM documents WHERE id = ?", id);
    }
}
