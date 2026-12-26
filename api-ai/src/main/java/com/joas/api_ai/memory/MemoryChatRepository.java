package com.joas.api_ai.memory;

import com.joas.api_ai.chat.ChatMessage;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public class MemoryChatRepository {

    private final JdbcTemplate jdbcTemplate;

    public MemoryChatRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public String generateChatId(String userId, String description) {
        final String sql = "INSERT INTO chat_memory (user_id, description) VALUES (?, ?) RETURNING conversation_id";

        return jdbcTemplate.queryForObject(sql, String.class, userId, description);
    }


    public List<Chat> getAllChatsForUser(String userId) {
        // Implement logic to retrieve all chats for the given userId
        final String sql = "SELECT conversation_id, user_id, description FROM chat_memory WHERE user_id = ?";

        return jdbcTemplate.query(
                sql,
                (rs, _) -> new Chat(rs.getString("conversation_id"), rs.getString("description")),
                userId
        );
    }

    public List<ChatMessage> getChatMessages(String chatId) {
        // Implement logic to retrieve all messages for the given chatId
        final String sql = "SELECT message_content, message_type FROM ai_session_event WHERE session_id = ? ORDER BY timestamp ASC";

        return jdbcTemplate.query(
                sql,
                (rs, _) -> new ChatMessage(rs.getString("message_content"), rs.getString("message_type").equalsIgnoreCase("ASSISTANT")),
                chatId
        );
    }

    public int deleteChat(UUID chatId) {
        final String sql = "DELETE FROM chat_memory WHERE conversation_id = ?";
        return jdbcTemplate.update(sql, chatId);
    }
}
