# Weather & Currency AI Agent

A conversational AI agent built with **Spring Boot 3.5** and **Spring AI 1.1.2** that provides real-time weather lookups and currency conversions through natural language. Powered by Google's Gemini model, the agent intelligently decides when to invoke external tools and maintains conversation history across sessions using a JDBC-backed chat memory store.

![Java](https://img.shields.io/badge/Java-25-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.11-green)
![Spring AI](https://img.shields.io/badge/Spring%20AI-1.1.2-blue)

---

## Table of Contents

- [Features](#features)
- [Architecture](#architecture)
- [Tech Stack](#tech-stack)
- [Prerequisites](#prerequisites)
- [Getting Started](#getting-started)
- [Configuration](#configuration)
- [API Endpoints](#api-endpoints)
- [Docker](#docker)
- [Project Structure](#project-structure)
- [H2 Console](#h2-console)
- [Demo](#demo)
- [Troubleshooting](#troubleshooting)

---

## Features

- **Natural Language Chat** — Ask questions in plain English; the AI determines whether to call a tool or respond directly.
- **Weather Lookup** — Fetches real-time weather data from the [OpenWeather API](https://openweathermap.org/api) for any city.
- **Currency Conversion** — Converts amounts between currencies using the [Frankfurter API](https://api.frankfurter.dev/).
- **Conversation Memory** — Persists chat history per session in an H2 file-based database via Spring AI's JDBC Chat Memory Repository.
- **Session Management** — Uses HTTP cookies (`chat_id`) to track individual conversations across requests.
- **Built-in Chat UI** — Ships with a responsive single-page HTML/JS chat interface accessible at the root URL.

---

## Architecture

```
┌────────────────────────┐
│   Browser (index.html) │
│   Chat UI (Marked.js)  │
└──────────┬─────────────┘
           │ HTTP (GET /ask, GET /history, DELETE /clear)
           ▼
┌────────────────────────────────────────────┐
│         Spring Boot Application            │
│                                            │
│  ┌──────────────────────────────────────┐  │
│  │  WeatherAndCurrencyController        │  │
│  │  (REST endpoints + ChatClient)       │  │
│  └──────────────┬───────────────────────┘  │
│                 │                           │
│  ┌──────────────▼───────────────────────┐  │
│  │  Spring AI ChatClient                │  │
│  │  + MessageChatMemoryAdvisor          │  │
│  │  + Tool Functions (auto-invoked)     │  │
│  └──────┬───────────────────┬───────────┘  │
│         │                   │              │
│  ┌──────▼──────┐    ┌──────▼──────────┐   │
│  │WeatherService│    │CurrencyService  │   │
│  │(OpenWeather) │    │(Frankfurter API)│   │
│  └─────────────┘    └─────────────────┘   │
│                                            │
│  ┌──────────────────────────────────────┐  │
│  │  H2 File DB (JDBC Chat Memory)      │  │
│  │  ./data/ai_memory_db                 │  │
│  └──────────────────────────────────────┘  │
└────────────────────────────────────────────┘
           │
           ▼
┌─────────────────────────┐
│  Google Gemini API       │
│  (gemini-3.1-flash-lite) │
└─────────────────────────┘
```

---

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Java 25 |
| Framework | Spring Boot 3.5.11 |
| AI Integration | Spring AI 1.1.2 (Google GenAI Starter) |
| LLM | Google Gemini 3.1 Flash Lite Preview |
| Persistence | H2 (file-based) + Spring Data JPA |
| Chat Memory | `spring-ai-starter-model-chat-memory-repository-jdbc` |
| HTTP Client | Spring `RestClient` |
| Build Tool | Maven 3.x |
| Containerization | Docker (multi-stage build) |
| Frontend | Vanilla HTML/CSS/JS + Marked.js (Markdown rendering) |
| Code Generation | Lombok |

---

## Prerequisites

- **Java 25** (Eclipse Temurin or equivalent)
- **Maven 3.x**
- **Google AI API Key** — [Get one here](https://aistudio.google.com/app/apikey)
- **OpenWeather API Key** — [Sign up here](https://openweathermap.org/appid)
- *(Optional)* Docker, for containerized deployment

---

## Getting Started

### 1. Clone the repository

```bash
git clone https://github.com/<your-username>/Weather_And_Currency_AI_Agent.git
cd Weather_And_Currency_AI_Agent
```

### 2. Set environment variables

```bash
# Linux/macOS
export GOOGLE_API_KEY=your_google_api_key
export WEATHER_API_KEY=your_openweather_api_key

# Windows (cmd)
set GOOGLE_API_KEY=your_google_api_key
set WEATHER_API_KEY=your_openweather_api_key
```

### 3. Build and run

```bash
mvn clean package -DskipTests
java -jar target/weather-currency-agent-0.0.1-SNAPSHOT.jar
```

Or run directly during development:

```bash
mvn spring-boot:run
```

### 4. Open the chat UI

Navigate to **http://localhost:8080** in your browser.

---

## Configuration

All configuration lives in `src/main/resources/application.properties`:

| Property | Description | Default |
|----------|-------------|---------|
| `spring.ai.google.genai.api-key` | Google GenAI API key | `${GOOGLE_API_KEY}` |
| `spring.ai.google.genai.chat.options.model` | Gemini model name | `gemini-3.1-flash-lite-preview` |
| `app.weather.api-url` | OpenWeather base URL | `https://api.openweathermap.org/data/2.5/weather` |
| `app.weather.api-key` | OpenWeather API key | `${WEATHER_API_KEY}` |
| `app.currency.api-url` | Frankfurter API base URL | `https://api.frankfurter.dev/v1` |
| `spring.datasource.url` | H2 JDBC URL | `jdbc:h2:file:./data/ai_memory_db;DB_CLOSE_DELAY=-1` |
| `spring.datasource.username` | DB username | `sa` |
| `spring.datasource.password` | DB password | `password` |
| `spring.h2.console.enabled` | Enable H2 web console | `true` |

---

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/ask?message={text}` | Send a chat message to the AI agent. Returns the AI response as plain text. Sets a `chat_id` cookie on first request. |
| `GET` | `/history` | Retrieve conversation history for the current session (requires `chat_id` cookie). |
| `DELETE` | `/clear` | Clear conversation history and remove the session cookie. |

### Example Usage (cURL)

```bash
# Ask a question (first request sets the cookie)
curl -c cookies.txt "http://localhost:8080/ask?message=What's+the+weather+in+Tokyo"

# Follow-up question (uses existing session)
curl -b cookies.txt "http://localhost:8080/ask?message=Convert+100+USD+to+JPY"

# View conversation history
curl -b cookies.txt "http://localhost:8080/history"

# Clear conversation
curl -b cookies.txt -X DELETE "http://localhost:8080/clear"
```

---

## Docker

### Build the image

```bash
docker build -t weather-currency-agent .
```

### Run the container

```bash
docker run -p 8080:8080 \
  -e GOOGLE_API_KEY="your_key" \
  -e WEATHER_API_KEY="your_key" \
  weather-currency-agent
```

### Persist conversation history (volume mount)

The H2 database stores chat history at `/app/data/` inside the container. To persist data across container restarts, mount a volume:

```bash
docker run -p 8080:8080 \
  -v ./data:/app/data \
  -e GOOGLE_API_KEY="your_key" \
  -e WEATHER_API_KEY="your_key" \
  weather-currency-agent
```

> Without the volume mount, conversation history is lost when the container is removed.

The Dockerfile uses a **multi-stage build**:
1. **Stage 1** — Builds the JAR using `maven:3-eclipse-temurin-25`
2. **Stage 2** — Runs the app on `eclipse-temurin:25-jdk-alpine`

---

## Project Structure

```
src/main/
├── java/com/example/weather_agent/
│   ├── WeatherAndCurrencyAgentApplication.java   # Spring Boot entry point
│   ├── WeatherAndCurrencyController.java         # REST controller + ChatClient setup
│   ├── WeatherAndCurrencyConfig.java             # Bean definitions: tool functions & chat memory
│   ├── WeatherService.java                       # OpenWeather API integration
│   ├── CurrencyService.java                      # Frankfurter API integration
│   └── WeatherAndCurrency.java                   # Response record (DTO)
├── resources/
│   ├── application.properties                    # App configuration
│   └── static/
│       ├── index.html                            # Chat UI
│       └── js/
│           └── marked.umd.js                     # Markdown parser for rendering AI responses
data/
├── ai_memory_db.mv.db                           # H2 persistent storage (auto-created)
```

---

## H2 Console

The H2 web console is enabled for inspecting persisted conversation data:

- **URL**: http://localhost:8080/h2-console
- **JDBC URL**: `jdbc:h2:file:./data/ai_memory_db`
- **Username**: `sa` (or as configured)
- **Password**: `password` (or as configured)

---

## Demo

A video demo of the application is included in the repository:

📹 [`Demo_Weather_And_Currency_Agent.mp4`](Demo_Weather_And_Currency_Agent.mp4)

---

## Troubleshooting

| Issue | Solution |
|-------|----------|
| App fails to start | Ensure Java 25 is installed and `JAVA_HOME` is set correctly. |
| AI model returns errors | Verify `GOOGLE_API_KEY` is valid and has access to the Gemini model. |
| Weather lookup fails | Check that `WEATHER_API_KEY` is valid and OpenWeather API is reachable. |
| Currency conversion fails | Ensure currency codes are valid ISO 4217 codes (e.g., `USD`, `INR`, `EUR`). |
| H2 lock errors | Stop other instances accessing the same `./data/ai_memory_db` file. |
| Cookie not persisting | Ensure requests are sent to the same origin (localhost:8080). |

---

## Security Notes

> ⚠️ **Do not commit API keys or passwords to version control.**

- Store secrets in environment variables or a `.env` file (add `.env` to `.gitignore`).
- The `data/` directory contains persisted conversation history. Remove it before publishing if privacy is a concern.

---

## License

This project is for educational/demonstration purposes.