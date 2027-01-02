# angular-ai

Frontend do [spring-ai-angular](../README.md). Cada página consome um recurso de IA da API [`api-ai`](../api-ai/README.md).

> Inspirado no `angular-ai` do projeto [loiane/spring-ai-angular](https://github.com/loiane/spring-ai-angular), da Loiane Groner.

## Stack

- **Angular 22** com componentes standalone, sem NgModules
- **Zoneless** (sem `zone.js`): o estado fica em **signals** e `httpResource`
- **Angular Material** e ícones Material Symbols Outlined
- [`marked`](https://marked.js.org) para exibir as respostas do modelo em Markdown
- **Vitest** + jsdom nos testes, via `ng test`
- Prettier para formatação

## Como rodar

A API precisa estar rodando em `localhost:8080` (veja o [README da api-ai](../api-ai/README.md)).

```bash
npm install
npm start          # http://localhost:4200
```

O `npm start` roda `ng serve --proxy-config proxy.conf.js`, que encaminha tudo em `/api` para `http://localhost:8080`. Por isso o backend não precisa de CORS. Use `npm start`, e não `ng serve` puro, senão o proxy não entra.

## Comandos

```bash
npm start                                              # dev server com proxy
npm run build                                          # build de produção em dist/
npm test -- --watch=false                              # todos os testes uma vez
npm test -- --watch=false --include=src/app/app.spec.ts  # um arquivo de spec
npm test -- --watch=false --filter="^SimpleChat"       # por nome (regex)
npx prettier --write src                               # formatar
```

O `ng test` compila o app inteiro antes, então um erro de template ou de tipo em qualquer lugar derruba todos os specs. Não há framework de e2e configurado.

## Páginas

Todas as rotas são carregadas sob demanda (`loadComponent` em `app.routes.ts`). Uma rota desconhecida volta para `/simple-chat`.

| Rota | Pasta | Endpoint | O que faz |
| --- | --- | --- | --- |
| `/simple-chat` | `chat/simple-chat` | `/api/chat` | Chat de uma pergunta e uma resposta |
| `/memory-chat` | `chat/memory-chat` | `/api/chat-memory` | Lista de conversas salvas (`chat-list`) e painel da conversa (`chat-panel`). Criar, continuar e apagar conversas |
| `/document-chat` | `chat/document-chat` | `/api/rag` | Upload de PDFs, lista de documentos e perguntas com resposta em streaming e fontes (página e trecho) |
| `/flight-reservation` | `flight` | `/api/flight-reservations`, `/api/concierge` | Lista de reservas e painel do Concierge. Quando o modelo quer cancelar, o `cancel-confirmation` pede a aprovação do passageiro antes |
| `/book-cover` | `book/cover-page` | `/api/books` | Envia a foto de uma capa e mostra o livro identificado |
| `/trip` | `trip` | `/api/trip` | Pedido de viagem em texto livre. Um card para cada especialista (voo, roteiro, orçamento, documentos) aparece à medida que o evento SSE chega |

## Estrutura

```
src/app/
├── app.ts / app.html      # shell: toolbar Material com os links + <router-outlet>
├── app.routes.ts          # rotas lazy
├── chat/                  # simple-chat, memory-chat, document-chat
├── flight/                # reservas + Concierge com confirmação
├── book/                  # identificação de capa
├── trip/                  # planejador de viagem (cards por etapa)
└── shared/
    ├── sse-client.ts          # POST que lê Server-Sent Events
    ├── shrink-image.ts        # reduz a foto antes do upload
    └── markdown-to-html-pipe.ts
```

Algumas decisões:

- **SSE com POST.** O `EventSource` do navegador só faz GET, então o `SseClient` usa o `HttpClient` com `reportProgress` e `observe: 'events'`, lê o texto parcial e emite o JSON de cada evento completo (blocos separados por `\n\n`).
- **Imagens menores e sem metadados.** O `shrinkImage` redesenha a foto em um canvas como JPEG de no máximo 1600 px. Isso reduz o upload e descarta metadados como a localização do GPS.
- **Nomes sem sufixo.** Arquivos e classes seguem o estilo novo do Angular: `simple-chat.ts` exporta `SimpleChat`.
- **Adicionar uma página** é criar o componente, registrar a rota em `app.routes.ts` e o link na toolbar em `app.html`.

## Créditos

Baseado nas ideias e na estrutura do projeto [loiane/spring-ai-angular](https://github.com/loiane/spring-ai-angular), da **[Loiane Groner](https://github.com/loiane)**.
