# api-ai

Backend do [spring-ai-angular](../README.md). É uma API REST em Spring Boot que concentra toda a lógica de IA do projeto e também publica um **servidor MCP** com as ferramentas de reservas de voo.

> Inspirado no `api-ai` do projeto [loiane/spring-ai-angular](https://github.com/loiane/spring-ai-angular), da Loiane Groner.

## Stack

- Java 25, Spring Boot 4.2 (`spring-boot-starter-webmvc`)
- Spring AI 2.1 (via `spring-ai-bom`)
  - **Google GenAI**: chat com `gemini-3.1-flash-lite` e embeddings com `gemini-embedding-001` (1536 dimensões)
  - **Session JDBC**: memória das conversas no Postgres
  - **pgvector** + `QuestionAnswerAdvisor` para RAG
  - **PDF Document Reader** para ingerir PDFs
  - **MCP Server WebMVC** (transporte *streamable HTTP*)
- PostgreSQL 18 com pgvector, subido pelo **Spring Boot Docker Compose** (`compose.yaml`)
- APIs externas gratuitas, sem chave: [Open-Meteo](https://open-meteo.com) (previsão do tempo) e [Frankfurter](https://frankfurter.dev) (câmbio)

## Configuração

Crie um arquivo `.env` nesta pasta (já ignorado pelo git). O `application.yaml` o importa com `spring.config.import`:

```properties
GOOGLE_GENAI_API_KEY=sua-chave-aqui
```

Variáveis opcionais:

| Variável / propriedade | Padrão | Para quê |
| --- | --- | --- |
| `DB_URL`, `DB_USER`, `DB_PASSWORD` | `mydatabase` / `myuser` / `secret` | Banco externo, se não usar o Docker Compose |
| `app.ai.timeout-ms` | `60000` | Timeout das chamadas ao Gemini (`GoogleGenAiConfig`) |

Ao subir, o Spring Boot inicia o container `pgvector/pgvector:pg18` do `compose.yaml` e roda `schema-postgresql.sql` e `data-postgresql.sql`, que criam as tabelas (sessões, conversas, `vector_store`, documentos e reservas) e inserem algumas reservas de exemplo.

A API escuta só em `127.0.0.1:8080`.

## Comandos

```bash
./mvnw spring-boot:run                     # sobe em localhost:8080 (precisa do Docker rodando)
./mvnw clean package                       # gera o jar em target/
./mvnw test                                # roda todos os testes
./mvnw test -Dtest=TripPlannerTest         # uma classe de teste
```

O arquivo [`api.http`](api.http) tem requisições de exemplo no formato do HTTP Client do IntelliJ.

## Módulos e endpoints

Cada recurso fica em um pacote de `com.joas.api_ai`.

### `chat`: chat simples

| Método | Rota | Corpo | Resposta |
| --- | --- | --- | --- |
| `POST` | `/api/chat` | `{ "message": "..." }` | `{ "message": "...", "isBot": true }` |

### `memory`: chat com memória

Cada conversa é uma sessão do Spring AI Session (JDBC). O `SessionAdvisors` envia ao modelo as últimas 20 mensagens. Ao criar uma conversa, um segundo `ChatClient`, sem memória, gera um título de até 30 caracteres.

| Método | Rota | Descrição |
| --- | --- | --- |
| `POST` | `/api/chat-memory/start` | Cria uma conversa a partir da primeira mensagem e devolve id, título e resposta |
| `POST` | `/api/chat-memory/{chatId}` | Envia uma mensagem na conversa |
| `GET` | `/api/chat-memory` | Lista as conversas |
| `GET` | `/api/chat-memory/{chatId}` | Histórico de mensagens |
| `DELETE` | `/api/chat-memory/{chatId}` | Apaga a conversa e a sessão |

### `rag`: perguntas sobre documentos

O PDF é lido página por página, quebrado em chunks de 800 tokens (sobreposição de 100) e gravado no pgvector com `document_id` e `filename` nos metadados. As perguntas passam pelo `QuestionAnswerAdvisor` (top 5), com um prompt que obriga o modelo a responder só com o contexto. Quando a resposta não está no documento, ele responde *"Não encontrei essa informação no documento."* e nenhuma fonte é devolvida.

| Método | Rota | Descrição |
| --- | --- | --- |
| `POST` | `/api/rag/upload` | Upload multipart (`file`, só PDF, até 10 MB) |
| `GET` | `/api/rag/documents` | Lista os documentos e o status (`PROCESSING`, `READY`, `ERROR`) |
| `GET` | `/api/rag/documents/{id}` | Um documento |
| `DELETE` | `/api/rag/documents/{id}` | Apaga o documento e os chunks |
| `POST` | `/api/rag/search` | Só a busca por similaridade: `{ "question", "documentId"? }` |
| `POST` | `/api/rag/ask` | Resposta completa com fontes |
| `POST` | `/api/rag/ask/stream` | A mesma resposta em SSE: pedaços do texto e, no fim, as fontes |

Sem `documentId`, a busca considera todos os documentos.

### `flight`: Concierge da SpringFly (tool calling com aprovação humana)

`FlightReservationTools` expõe ao modelo ferramentas `@Tool` para listar, buscar e cancelar reservas. A ferramenta `cancelReservation` **não é executada na hora**: a resposta volta com `awaitingDecision` e as reservas afetadas, e o frontend pede a confirmação do passageiro. A decisão vem em um segundo endpoint, e o `ConciergeService` executa (ou nega) a chamada pendente com `ToolCallingManager` e `ToolCallDecisions`, antes de devolver o resultado ao modelo.

| Método | Rota | Descrição |
| --- | --- | --- |
| `POST` | `/api/concierge` | `{ "message", "conversationId"?, "reservationId"? }` |
| `POST` | `/api/concierge/stream` | O mesmo, em SSE |
| `POST` | `/api/concierge/{conversationId}/decision` | `{ "approved": true \| false }` |
| `POST` | `/api/concierge/{conversationId}/decision/stream` | O mesmo, em SSE |
| `GET` | `/api/flight-reservations` | Lista as reservas |
| `GET` | `/api/flight-reservations/{id}` | Uma reserva |
| `GET` | `/api/flight-reservations/search?email=` | Reservas de um passageiro |
| `POST` | `/api/flight-reservations` | Cria uma reserva |
| `PUT` | `/api/flight-reservations/{id}/cancel` | Cancela direto, sem IA |

### `flight.mcp`: servidor MCP

O servidor se chama `springfly` e atende em **`http://localhost:8080/mcp`** (protocolo *streamable HTTP*). Ferramentas publicadas com `@McpTool`:

| Ferramenta | Tipo |
| --- | --- |
| `listReservations` | somente leitura |
| `getReservation` | somente leitura |
| `searchReservationsByEmail` | somente leitura |
| `cancelReservation` | destrutiva |

`cancelReservation` usa **MCP elicitation**: no meio da chamada, o servidor pergunta ao cliente se o passageiro confirma. Se o cliente não suporta elicitation, a ferramenta recusa o cancelamento. O `McpServerConfig` só aceita requisições com `Host` `localhost` ou `127.0.0.1` e sem `Origin` de página web, para que um site aberto no navegador não consiga chamar as ferramentas.

O cliente de exemplo está em [`../mcp-client-ai`](../mcp-client-ai/README.md).

### `book`: livros e capas

| Método | Rota | Descrição |
| --- | --- | --- |
| `GET` | `/api/books/by-author?author=` | Até 5 livros do autor, como saída estruturada (`AuthorBooks`) |
| `POST` | `/api/books/identify-cover` | Upload multipart (`file`) da foto de uma capa. Devolve título, autor, descrição e ISBN |

A identificação da capa é **multimodal**: o tipo da imagem é detectado pelos bytes (`ImageType`), a resposta usa a saída estruturada nativa do Gemini com validação de schema, e o ISBN passa pelo dígito verificador (`Isbn`). Se o ISBN não confere, ele é descartado em vez de ser inventado.

### `trip`: planejador de viagens com vários especialistas

| Método | Rota | Descrição |
| --- | --- | --- |
| `POST` | `/api/trip/details` | `{ "message" }` em texto livre (até 500 caracteres), devolve os dados extraídos (`TripDetails`) |
| `POST` | `/api/trip/plan/stream` | Plano completo em SSE |

O `TripPlanner` primeiro extrai origem, destino, datas, viajantes, orçamento, moeda e interesses. Depois roda quatro especialistas **em paralelo** com Reactor e emite um evento SSE assim que cada um termina:

| Evento | Especialista | Como funciona |
| --- | --- | --- |
| `details` | `TripParser` | Extração estruturada da mensagem |
| `flight` | `FlightSearch` | Voo mais barato entre três companhias fictícias (preço determinístico) |
| `itinerary` | `ItineraryWriter` | Roteiro dia a dia que leva em conta a previsão do Open-Meteo |
| `budget` | `BudgetPlanner` | Orçamento na moeda do usuário, com câmbio do Frankfurter (cache de 6 h) |
| `docs` | `TravelDocs` | Exigências de visto e passaporte via RAG nos PDFs enviados |
| `error` | | Falha de uma etapa, sem derrubar as outras |
| `done` | | Fim do stream |

Cada etapa tem timeout de 90 segundos, e o orçamento reaproveita o resultado do voo (`cache()`).

## Testes

Os testes em `src/test` cobrem as partes determinísticas: validação de ISBN, detecção do tipo de imagem, schema do livro, `TripDetails`, `TripPlanner` e as ferramentas MCP. `ApiAiApplicationTests` sobe o contexto inteiro e por isso precisa do Docker e da chave do Gemini.

## Créditos

Baseado nas ideias e na estrutura do projeto [loiane/spring-ai-angular](https://github.com/loiane/spring-ai-angular), da **[Loiane Groner](https://github.com/loiane)**.
