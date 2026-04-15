# 🇲🇦 Darija Translator — LLM-Powered RESTful Web Service

A Jakarta EE 10 REST API that translates text into **Moroccan Arabic Dialect (Darija)** using **Google Gemini 1.5 Flash**.

---

## 🏗️ Project Structure

```
translator-service/
├── pom.xml
└── src/main/
    ├── java/ma/ac/translator/
    │   ├── TranslatorApplication.java   ← JAX-RS activator (@ApplicationPath)
    │   ├── TranslatorResource.java      ← REST endpoint (/api/translate)
    │   ├── GeminiService.java           ← Gemini API client (CDI @ApplicationScoped)
    │   ├── TranslatorDTO.java           ← Request / Response / Error DTOs
    │   ├── TranslationException.java    ← Custom exception
    │   └── CORSFilter.java              ← CORS headers for browser clients
    └── webapp/WEB-INF/
        └── web.xml                      ← Basic Auth security + CORS filter config
```

---

## ⚙️ Prerequisites

| Tool | Version |
|------|---------|
| Java | 17+ |
| Maven | 3.8+ |
| TomEE Plus | 10.x |
| Google Gemini API Key | Free at https://ai.google.dev |

---

## 🚀 Quick Start

### 1. Get a free Gemini API key

Go to https://ai.google.dev/pricing#1_5flash and generate a key.

### 2. Set the environment variable

**Linux / macOS:**
```bash
export GEMINI_API_KEY=your_key_here
```

**Windows (CMD):**
```cmd
set GEMINI_API_KEY=your_key_here
```

**Windows (PowerShell):**
```powershell
$env:GEMINI_API_KEY="your_key_here"
```

### 3. Run with Maven (no TomEE installation needed)

```bash
mvn clean package tomee:run
```

The server starts on **http://localhost:8080/translator**

---

## 🔌 API Endpoints

### POST /api/translate  *(requires Basic Auth)*

Translate text to Darija.

**Request:**
```json
{
  "text": "Good morning, how are you?",
  "sourceLanguage": "English"
}
```

**Response:**
```json
{
  "originalText": "Good morning, how are you?",
  "translatedText": "صباح الخير، كيداير؟",
  "sourceLanguage": "English",
  "targetLanguage": "Darija (Moroccan Arabic)"
}
```

### GET /api/translate?text=Hello  *(requires Basic Auth)*

Quick test via query param.

### GET /api/translate/health  *(no auth)*

```json
{ "status": "UP", "service": "Darija Translator" }
```

---

## 🔐 Authentication

The API uses **HTTP Basic Authentication**.

Default dev credentials (set via `pom.xml` TomEE plugin):

| Username | Password |
|----------|----------|
| `apiuser` | `secret123` |

For production, add users to `$TOMEE_HOME/conf/tomcat-users.xml`:
```xml
<tomcat-users>
  <role rolename="api-users"/>
  <user username="apiuser" password="secret123" roles="api-users"/>
</tomcat-users>
```

---

## 🧪 Testing with cURL

```bash
# POST request
curl -X POST http://localhost:8080/translator/api/translate \
     -u apiuser:secret123 \
     -H "Content-Type: application/json" \
     -d '{"text":"Hello, how are you?"}'

# GET request
curl -u apiuser:secret123 \
     "http://localhost:8080/translator/api/translate?text=Hello"

# Health check (no auth)
curl http://localhost:8080/translator/api/translate/health
```

---

## 🧪 Testing with Postman

1. **Method:** POST
2. **URL:** `http://localhost:8080/translator/api/translate`
3. **Authorization tab:** Type = Basic Auth → Username: `apiuser` / Password: `secret123`
4. **Body tab:** raw → JSON → paste `{"text": "Hello world"}`
5. Send!

---

## 🔧 Configuration Reference

| Parameter | Where | Default |
|-----------|-------|---------|
| `GEMINI_API_KEY` | Environment variable | *(required)* |
| Server port | `pom.xml` → `<httpPort>` | `8080` |
| Context path | `pom.xml` → `<context>` | `translator` |
| Auth username | `pom.xml` → `<users>` | `apiuser` |
| Auth password | `pom.xml` → `<users>` | `secret123` |
| Gemini temperature | `GeminiService.java` | `0.3` |

---

## 📦 Build WAR for manual deployment

```bash
mvn clean package
# WAR is at: target/translator-service.war
# Copy to: $TOMEE_HOME/webapps/
```
