# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project context

`api-ai` is the Spring Boot backend of the `spring-ai-angular` repo (git root is the parent directory), a sample project showcasing Spring AI capabilities with an Angular frontend. The Angular frontend does not exist yet; only this API module is present.

Stack: Java 25, Spring Boot 4.2.x (`spring-boot-starter-webmvc`), Spring AI 2.1.x managed via the `spring-ai-bom`.

## Commands

Run from `api-ai/` using the Maven wrapper:

```bash
./mvnw spring-boot:run                     # start on localhost:8080
./mvnw clean package                       # build jar into target/
./mvnw test                                # run all tests
./mvnw test -Dtest=ApiAiApplicationTests   # single test class
./mvnw test -Dtest=ApiAiApplicationTests#contextLoads   # single test method
```

`api.http` holds sample requests (IntelliJ HTTP client format), e.g. `GET localhost:8080/ai?userInput=...`.

## Architecture

- `ChatController` builds a `ChatClient` from the auto-configured `ChatClient.Builder` and exposes `GET /ai?userInput=` which sends the input as a user prompt and returns the model's text response. The concrete model is chosen purely by which Spring AI model starter is on the classpath; no code references a specific provider.
- Configuration lives in `src/main/resources/application.yaml`. It imports a local, gitignored `.env` file (`spring.config.import: optional:file:.env[.properties]`) so secrets such as `OPENAI_API_KEY` are read as properties from there.

## Provider switch in progress

The pom currently has `spring-ai-starter-model-openai` commented out and `spring-ai-starter-model-vertex-ai-gemini` active, but `application.yaml` still only configures `spring.ai.openai.api-key`. Vertex AI Gemini needs its own properties (e.g. `spring.ai.vertex.ai.gemini.project-id` / `location`, plus Google Cloud credentials) before the app context, including the `contextLoads` test, will start. When changing providers, keep the starter dependency, `application.yaml`, and `.env` in sync.
