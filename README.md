# spring-ai-angular

Projeto de estudo que mostra, na prática, várias capacidades do **Spring AI** com um frontend em **Angular**. Cada tela do app explora um recurso diferente: chat simples, chat com memória, RAG sobre PDFs, tool calling com confirmação humana, saída estruturada com imagens, orquestração de vários "especialistas" em streaming e um servidor MCP com um cliente de terminal.

> Inspirado no projeto [loiane/spring-ai-angular](https://github.com/loiane/spring-ai-angular), da **Loiane Groner**. Veja a seção [Créditos](#créditos).

## Subprojetos

| Pasta | O que é | Stack |
| --- | --- | --- |
| [`api-ai`](api-ai/README.md) | API REST + servidor MCP, onde fica toda a lógica de IA | Java 25, Spring Boot 4.2, Spring AI 2.1, PostgreSQL + pgvector |
| [`angular-ai`](angular-ai/README.md) | Frontend com uma página para cada recurso | Angular 22, Angular Material, signals, zoneless |
| [`mcp-client-ai`](mcp-client-ai/README.md) | Chat de terminal que usa as ferramentas do servidor MCP da API | Java 25, Spring Boot 4.2, Spring AI MCP Client |

```
┌──────────────┐   /api (proxy)   ┌──────────────────┐     ┌────────────────────┐
│  angular-ai  │ ───────────────► │      api-ai      │ ──► │ Google Gemini      │
│  :4200       │   JSON / SSE     │      :8080       │     │ (chat + embedding) │
└──────────────┘                  │                  │     └────────────────────┘
                                  │  REST  +  /mcp   │ ──► PostgreSQL + pgvector
┌──────────────┐   MCP streamable │                  │ ──► Open-Meteo, Frankfurter
│ mcp-client-ai│ ───────────────► │                  │
│  (terminal)  │      HTTP        └──────────────────┘
└──────────────┘
```

## Recursos

| Recurso | Tela | O que demonstra |
| --- | --- | --- |
| Simple Chat | `/simple-chat` | `ChatClient` básico, uma pergunta e uma resposta |
| Memory Chat | `/memory-chat` | Várias conversas persistidas no Postgres com Spring AI Session (JDBC), título gerado pela IA |
| Document Chat | `/document-chat` | RAG: upload de PDF, embeddings no pgvector, perguntas com fontes citadas e resposta em streaming (SSE) |
| Flight Reservation | `/flight-reservation` | Concierge da companhia fictícia SpringFly com tool calling e aprovação humana antes de cancelar uma reserva |
| Book Cover | `/book-cover` | Entrada multimodal (foto da capa) e saída estruturada validada por schema |
| Trip Concierge | `/trip` | Vários especialistas em paralelo (voo, roteiro com previsão do tempo, orçamento com câmbio, documentos via RAG) transmitidos por SSE |
| MCP | terminal | As ferramentas de reservas publicadas via MCP, com *elicitation* para confirmar o cancelamento |

## Pré-requisitos

- **Java 25**
- **Node.js** com **npm 11** (para o Angular 22)
- **Docker** (o Postgres com pgvector sobe sozinho pelo Spring Boot Docker Compose)
- Uma chave da **Google Gemini API** ([Google AI Studio](https://aistudio.google.com/apikey))

## Como rodar

**1. Configure a chave.** Crie `api-ai/.env` (ele está no `.gitignore`):

```properties
GOOGLE_GENAI_API_KEY=sua-chave-aqui
```

O `mcp-client-ai` lê esse mesmo arquivo, então não é preciso repetir a chave.

**2. Suba a API** (o container do Postgres é criado automaticamente):

```bash
cd api-ai
./mvnw spring-boot:run
```

**3. Suba o frontend** em outro terminal:

```bash
cd angular-ai
npm install
npm start
```

Abra <http://localhost:4200>. O dev server encaminha `/api` para `localhost:8080`.

**4. (Opcional) Converse pelo terminal via MCP**, com a API rodando:

```bash
cd mcp-client-ai
./mvnw spring-boot:run
```

Experimente algo como `quais são as reservas da maria@example.com?` ou `cancele a reserva FR-A1B2C3D4`.

## Créditos

Este projeto foi fortemente inspirado no repositório **[loiane/spring-ai-angular](https://github.com/loiane/spring-ai-angular)**, criado pela **[Loiane Groner](https://github.com/loiane)**. A ideia de juntar Spring AI e Angular em um monorepo de exemplo, a divisão em `api-ai`, `angular-ai` e `mcp-client-ai` e boa parte dos recursos explorados aqui (chat simples, chat com memória, chat com documentos via RAG, reservas de voo com tools, busca de livros e o servidor MCP com cliente separado) vieram do trabalho dela.

Se você quer aprender Spring AI e Angular, vale muito conferir o material da Loiane:

- Repositório original: <https://github.com/loiane/spring-ai-angular>
- Série em vídeo (PT-BR), começando por [Spring AI + Angular: Introdução](https://youtu.be/10oDBG6V5Q8)
- Blog: [Getting started with intelligent Java applications using Spring AI](https://loiane.com/2024/12/getting-starting-with-intelligent-java-applications-using-spring-ai/) e [Intelligent Java applications using Spring AI and Gemini](https://loiane.com/2025/01/intelligent-java-applications-using-spring-ai-and-gemini/)

Obrigado, Loiane, por compartilhar tanto conteúdo de qualidade com a comunidade!

## Licença

Distribuído sob a licença MIT. Veja [LICENSE](LICENSE).
