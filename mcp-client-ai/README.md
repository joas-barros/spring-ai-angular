# mcp-client-ai

Chat de terminal que conversa com o **Concierge da SpringFly** usando as ferramentas que a [`api-ai`](../api-ai/README.md) publica como **servidor MCP**. É o mesmo Concierge da tela de reservas do Angular, só que aqui as ferramentas não ficam dentro da aplicação: ele as descobre e chama pelo protocolo MCP.

> Inspirado no `mcp-client-ai` do projeto [loiane/spring-ai-angular](https://github.com/loiane/spring-ai-angular), da Loiane Groner.

## Stack

- Java 25, Spring Boot 4.2, sem servidor web (`web-application-type: none`)
- Spring AI 2.1
  - **MCP Client** (transporte *streamable HTTP*)
  - **Google GenAI** (`gemini-3.1-flash-lite`)
  - **Session Advisor** com repositório em memória (a conversa some quando o programa fecha)

## Como funciona

```
Você ──► TerminalChat ──► Gemini
              │              │ pede para chamar uma ferramenta
              ▼              ▼
        ToolCallbackProvider (MCP) ──HTTP──► api-ai  /mcp  (servidor "springfly")
                                                │
  PassengerConfirmation ◄──── elicitation ──────┘  "Cancelar a reserva FR-...? (s/n)"
```

- **`TerminalChat`** é um `ApplicationRunner` que lê o que você digita, manda para o `ChatClient` e imprime a resposta. O `ChatClient` recebe como `defaultTools` o `ToolCallbackProvider` que o Spring AI monta a partir das ferramentas do servidor MCP, e guarda as últimas 20 mensagens da conversa.
- **`PassengerConfirmation`** trata a **elicitation** do MCP. Quando o modelo chama `cancelReservation`, o servidor pausa a ferramenta e pergunta ao cliente se o passageiro confirma. Este método (`@McpElicitation(clients = "flight-reservations")`) mostra a pergunta no terminal e responde `ACCEPT` com `{ "confirm": true }` se você digitar `s`, ou `DECLINE` em qualquer outro caso.

Quem decide se a reserva é cancelada é o servidor, e não o modelo. Se o cliente não responder à elicitation, a reserva não é cancelada.

## Configuração

O `application.yaml` importa o `.env` da API (`../api-ai/.env`), então a chave é a mesma:

```properties
GOOGLE_GENAI_API_KEY=sua-chave-aqui
```

A conexão MCP se chama `flight-reservations` e aponta para `http://localhost:8080/mcp`, com timeout de 3 minutos (tempo para você responder à confirmação). Os logs ficam em `warn` para não poluir o terminal.

## Como rodar

1. Suba a `api-ai` (veja o [README dela](../api-ai/README.md)).
2. Nesta pasta:

```bash
./mvnw spring-boot:run
```

Exemplo de conversa, usando as reservas de exemplo do banco:

```
SpringFly Concierge. Digite 'sair' para encerrar.

Você: quais são as reservas da maria@example.com?
Concierge: A Maria Souza tem duas reservas confirmadas: FR-A1B2C3D4 (FOR → GRU) e FR-B2C3D4E5 (GRU → FOR).

Você: cancele a FR-A1B2C3D4

[flight-reservations pergunta] Cancelar a reserva FR-A1B2C3D4, voo SF101 de FOR para GRU em ..., de Maria Souza? (s/n) s
Concierge: Pronto, a reserva FR-A1B2C3D4 foi cancelada.

Você: sair
```

As respostas do modelo variam a cada execução.

## Comandos

```bash
./mvnw spring-boot:run      # abre o chat no terminal
./mvnw clean package        # gera o jar em target/
./mvnw test                 # roda os testes
```

## Créditos

Baseado nas ideias e na estrutura do projeto [loiane/spring-ai-angular](https://github.com/loiane/spring-ai-angular), da **[Loiane Groner](https://github.com/loiane)**.
