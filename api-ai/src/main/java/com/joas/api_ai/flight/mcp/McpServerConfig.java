package com.joas.api_ai.flight.mcp;

import io.modelcontextprotocol.server.transport.DefaultServerTransportSecurityValidator;
import org.springframework.ai.mcp.customizer.McpServerCustomizer;
import org.springframework.ai.mcp.server.webmvc.transport.WebMvcStreamableServerTransportProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class McpServerConfig {

    /**
     * Refuses requests made by web pages (Origin) and requests that arrive under another name (Host).
     */
    @Bean
    McpServerCustomizer<WebMvcStreamableServerTransportProvider.Builder> localOnly() {
        return builder -> builder.securityValidator(DefaultServerTransportSecurityValidator.builder()
                .allowedHosts(List.of("localhost:*", "127.0.0.1:*"))
                .build());
    }
}
