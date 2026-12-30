package com.joas.api_ai.book;

import com.joas.api_ai.book.model.AuthorBooks;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class BookService {

    private final ChatClient chatClient;

    public BookService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    public AuthorBooks findByAuthor(String author) {
        return chatClient.prompt()
                .user(u -> u.text("Liste até 5 livros escritos por {author}. Se não conhecer o autor, devolva a lista vazia.")
                        .param("author", author))
                .call()
                .entity(AuthorBooks.class);
    }
}
