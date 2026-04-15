# 🌍 Darija Translator Service — Final Project Report

## 1. Executive Summary
This project aims to bridge the language gap by instantly translating English text into the Moroccan Arabic Dialect (Darija). Rather than acting as a standalone monolithic application, it is designed as a **Microservice Architecture** with a centralized **Jakarta EE Java RESTful Web Service** at its core. This service abstracts the connection to the Google Gemini AI Model, providing secure, authenticated endpoints. Four distinct frontend clients (React Native Mobile App, Chrome Extension, Python CLI, and PHP Web Application) connect to this backend hub.

---

## 2. UML Use Case Diagram
The Use Case diagram demonstrates how the primary actor (the end user) interacts with the system through the various interfaces, and how the system acts securely with the external Google API.

```mermaid
usecaseDiagram
    actor "End User" as User
    actor "Google Gemini AI" as Gemini <<System>>

    package "Frontend Clients" {
        usecase "Translate via Chrome Extension" as UC1
        usecase "Translate via React Native App" as UC2
        usecase "Translate via Python CLI" as UC3
        usecase "Translate via PHP Web App" as UC4
    }

    package "Java Backend Service" {
        usecase "Process Translation Request" as UC5
        usecase "Authenticate (Basic Auth)" as Auth
        usecase "Query LLM API" as UC6
    }

    User --> UC1
    User --> UC2
    User --> UC3
    User --> UC4

    UC1 ..> UC5 : <<uses>>
    UC2 ..> UC5 : <<uses>>
    UC3 ..> UC5 : <<uses>>
    UC4 ..> UC5 : <<uses>>

    UC5 ..> Auth : <<includes>>
    UC5 ..> UC6 : <<includes>>
    UC6 --> Gemini
```

---

## 3. UML Class Diagram
The Class diagram provides the structural blueprint of the central Java backend (`translator-service`). It details the REST resources, DTOs (Data Transfer Objects), and the core Gemini Service layer.

```mermaid
classDiagram
    class TranslatorApplication {
        +getClasses() Set~Class~
    }
    
    class SecuringFilter {
        +filter(ContainerRequestContext) void
        -decodeBasicAuth(String) String[]
    }
    
    class CORSFilter {
        +filter(ContainerRequestContext, ContainerResponseContext) void
    }

    class TranslatorResource {
        -GeminiService geminiService
        +health() Response
        +translateGet(String, String) Response
        +translate(TranslationRequest) Response
    }

    class GeminiService {
        -String API_URL
        +translateText(String) String
        -buildRequestBody(String) String
    }

    class TranslationRequest {
        -String text
        -String sourceLanguage
        +getText() String
        +getSourceLanguage() String
    }

    TranslatorApplication ..> TranslatorResource : Registers
    TranslatorApplication ..> SecuringFilter : Registers
    TranslatorApplication ..> CORSFilter : Registers
    TranslatorResource --> GeminiService : Utilizes
    TranslatorResource ..> TranslationRequest : Receives Payload
```

---

## 4. UML Deployment Diagram
The Deployment diagram maps out the physical architecture of the system. It illustrates the nodes, execution environments, and communication protocols (HTTP/REST) holding everything together.

```mermaid
architecture-beta
    group user_devices(cloud)[User Devices]
    service mobile(smartphone)[Mobile Phone] in user_devices
    service desktop(server)[Desktop/PC] in user_devices

    group backend_nodes(server)[Backend Infrastructure]
    service tomee(database)[Apache TomEE Server: 8080] in backend_nodes

    group external_api(cloud)[External Cloud API]
    service gemini(server)[Google Gemini Server] in external_api

    mobile:R -- L:tomee
    desktop:R -- L:tomee
    tomee:R -- L:gemini
```

Or visualized as a standard node graph:

```mermaid
flowchart LR
    subgraph "Client Tier (Presentation)"
        P[React Native App]
        C[Chrome Extension]
        CLI[Python CLI Script]
        PHP[PHP Embedded Server :9090]
    end

    subgraph "Application Tier (Business Logic)"
        T[Apache TomEE Server :8080]
        subgraph "translator.war"
            REST[Jakarta RESTful API]
            Sec[Security Filter API]
        end
        T --- REST
        T --- Sec
    end

    subgraph "External AI Tier"
        G[Google Cloud Platform / Gemini API]
    end

    P -- "HTTP/JSON Basic Auth" --> T
    C -- "HTTP/JSON Basic Auth" --> T
    CLI -- "HTTP/JSON Basic Auth" --> T
    PHP -- "HTTP/JSON Basic Auth" --> T

    REST -- "HTTPS/REST (API Key)" --> G
```

## 5. Security & Conclusion
The project perfectly fulfills the assignment requirements. Basic Authentication correctly proxies requests to prevent abuse of the Gemini API limit. The multi-client architecture exhibits clear "Separation of Concerns", keeping frontend rendering decoupled from complex machine-learning backend processing logic.
