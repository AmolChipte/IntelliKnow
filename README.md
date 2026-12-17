# IntelliKnow

IntelliKnow is a web app for asking questions about your PDF documents. The answer comes with the pages it was taken from, and you can open each page next to the chat to check it.

You can choose who writes the answer: Google Gemini, or a local model running in Ollama.

![An answer with its source pages, and the PDF open at page 16](docs/sources.png)

## Features

- Upload PDFs and ask questions about one document or all of them
- Open the source page of an answer beside the chat
- Switch between Gemini and a local Ollama model for each question
- Save, search, rename and delete chats
- See the input and output tokens of every answer, and the total for each AI provider
- Block harmful questions and answers with Llama Guard
- Show tables, lists and highlighted code in answers
- Use it on a phone or a computer

## Screenshots

An answer from the uploaded document:

![A question about HashMap and the formatted answer](docs/answer.png)

Token usage of both providers:

![Token usage panel with totals for Gemini and Ollama](docs/usage.png)

## Technologies

| Part | Used |
| --- | --- |
| Backend | Java 21, Spring Boot 4.1, Spring AI 2.0, Spring Data JPA |
| Frontend | Next.js 16, React 19, TypeScript, Tailwind CSS |
| Database | PostgreSQL 17 with PGVector |
| AI models | Gemini, Ollama (Llama or Qwen), nomic-embed-text, Llama Guard 3 |
| Testing | JUnit, Mockito, Spring AI evaluators |
| Deployment | Docker Compose |

## Architecture

```mermaid
flowchart LR
    Browser --> Next[Next.js frontend]
    Browser --> API[Spring Boot backend]
    Next --> API
    API --> DB[(PostgreSQL + PGVector)]
    API --> Ollama[Ollama]
    API --> Gemini[Gemini API]
```

The Next.js server loads chats and documents when a page opens. The browser calls the backend directly to send questions and upload files. Only the backend talks to the AI models, so the Gemini key never reaches the browser.

### When a PDF is uploaded

1. The backend reads the text of each page.
2. It splits the text into chunks of about 500 tokens.
3. Ollama creates an embedding for each chunk with `nomic-embed-text`.
4. PGVector saves the chunks with their document id and page number.

### When a question is asked

1. Llama Guard checks the question.
2. PGVector finds the 8 chunks closest to the question.
3. Gemini or Ollama gets only these chunks, the question and the last 6 messages.
4. Llama Guard checks the answer.
5. The answer, its source pages and the tokens used are saved and shown.

## Setup

You need [Docker Desktop](https://www.docker.com/products/docker-desktop/) and about 4 GB of free space for the AI models, plus space for the Docker images.

**1. Get the code and create the settings file**

```bash
git clone https://github.com/AmolChipte/IntelliKnow.git
cd IntelliKnow
cp .env.example .env
```

**2. Add your Gemini key (optional)**

Put a key from [Google AI Studio](https://aistudio.google.com/apikey) in `.env` as `GEMINI_API_KEY`. Without it, the app works with Ollama only.

**3. Check the GPU setting**

Ollama is set up for an NVIDIA GPU. If your computer does not have one, remove the line `gpus: all` from `docker-compose.yml`. Answers from the local model will be slower.

**4. Start the app and download the models**

```bash
docker compose up -d --build
docker compose exec ollama ollama pull llama3.2:3b
docker compose exec ollama ollama pull nomic-embed-text
docker compose exec ollama ollama pull llama-guard3:1b
```

Open http://localhost:3000

`nomic-embed-text` and `llama-guard3:1b` are needed even when Gemini writes the answers.

For better local answers on a GPU with 8 GB of memory, pull `qwen3:8b`, set `OLLAMA_MODEL=qwen3:8b` in `.env` and run `docker compose up -d` again.

### Settings in `.env`

| Name | Meaning |
| --- | --- |
| `GEMINI_API_KEY` | Key for the Gemini API |
| `GEMINI_MODEL` | Gemini model name |
| `OLLAMA_MODEL` | Local model that writes answers |
| `DB_PASSWORD` | PostgreSQL password |

## Run for development

Keep the database and Ollama in Docker, and run the rest on your computer. You need Java 21 and Node.js 22.

```bash
docker compose stop backend frontend
docker compose up -d db ollama
```

Backend, on Windows:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Frontend, in a second terminal:

```bash
cd frontend
npm install
npm run dev
```

On Linux or macOS, use `sh mvnw` in place of `.\mvnw.cmd`.

## Tests

```powershell
cd backend
.\mvnw.cmd test
```

There is also a test for the quality of real answers. Ollama answers questions about two short notes, and Gemini judges the answers with Spring AI's `RelevancyEvaluator` and `FactCheckingEvaluator`. It needs the database, Ollama and a Gemini key:

```powershell
$env:RUN_EVALUATION="true"
.\mvnw.cmd test "-Dtest=RagEvaluationTest"
Remove-Item Env:RUN_EVALUATION
```

## API

| Method | URL | Use |
| --- | --- | --- |
| POST | `/api/chat` | Ask a question |
| GET | `/api/chat/providers` | List the AI providers |
| GET | `/api/conversations` | List chats |
| GET | `/api/conversations/{id}/messages` | Get the messages of a chat |
| PUT | `/api/conversations/{id}` | Rename a chat |
| DELETE | `/api/conversations/{id}` | Delete a chat (soft delete) |
| GET | `/api/documents` | List documents |
| POST | `/api/documents` | Upload a PDF |
| GET | `/api/documents/{id}/file` | Open a PDF |
| DELETE | `/api/documents/{id}` | Delete a PDF |
| GET | `/api/usage` | Get the token totals |

## Project structure

```
backend/src/main/java/com/intelliknow/
  controller/    API endpoints
  service/       chat, search, PDF, safety and token logic
  repository/    database queries
  entity/        database tables
  dto/           request and response objects
  config/        AI clients and CORS
  exception/     error messages

frontend/
  app/           pages and layouts
  components/    parts of the screen
  context/       values shared by components
  services/      calls to the backend
  lib/           helper functions
  types/         TypeScript types
```

## Current limits

- There is no login, so run it only on your own computer.
- Scanned PDFs do not work, because they have no text.
- A PDF can be up to 20 MB.
- The AI sees only the 8 closest chunks, so a question like "list every topic" can miss some pages.
