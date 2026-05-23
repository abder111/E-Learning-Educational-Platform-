# 🚀 Agentic AI Educational Platform

![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.0-brightgreen.svg?logo=springboot)
![Java](https://img.shields.io/badge/Java-17-orange.svg?logo=java)
![Thymeleaf](https://img.shields.io/badge/Thymeleaf-UI-blue.svg?logo=thymeleaf)
![AI](https://img.shields.io/badge/AI-LLM%20%7C%20RAG-purple.svg?logo=openai)
![Security](https://img.shields.io/badge/Security-Spring%20Security-red.svg?logo=springsecurity)

Welcome to the **Secure Educational Platform with Generative AI** (LLM + RAG + AI Agent). This project transforms the traditional Learning Management System (LMS) into a fully intelligent, adaptive, and automated educational experience.

## ✨ Key Features

Unlike classic LMS platforms, this application automates the learning lifecycle through advanced Artificial Intelligence:
- 🧠 **Smart Quiz Generation**: Automatically generates MCQ quizzes based on course content.
- 🎯 **Adaptive Difficulty**: Dynamically adjusts questions based on the student's performance and history.
- 📚 **Retrieval-Augmented Generation (RAG)**: Extracts context directly from course materials to prevent AI hallucinations.
- 🔐 **Robust Security**: Role-based access control (Admin, Teacher, Student) using Spring Security.

---

## 🏗️ Crazy Architecture

Our architecture is designed for scalability, security, and AI-first interactions. It blends traditional enterprise patterns with cutting-edge AI orchestration.

```mermaid
graph TD
    %% Styling
    classDef frontend fill:#3498db,stroke:#2980b9,stroke-width:2px,color:#fff;
    classDef backend fill:#2ecc71,stroke:#27ae60,stroke-width:2px,color:#fff;
    classDef ai fill:#9b59b6,stroke:#8e44ad,stroke-width:2px,color:#fff;
    classDef db fill:#f1c40f,stroke:#f39c12,stroke-width:2px,color:#fff;

    %% Nodes
    UI[🖥️ Frontend <br/> Thymeleaf & HTML5]:::frontend
    Controller[🎮 Spring MVC <br/> Controllers]:::backend
    Service[⚙️ Business Logic <br/> Services]:::backend
    
    subgraph "🤖 AI Orchestration Layer"
        Agent[🧠 AI Agent <br/> Decision Maker]:::ai
        RAG[🔍 RAG Engine <br/> Document Retriever]:::ai
        LLM[💬 LLM Client <br/> Groq/Ollama API]:::ai
    end

    Repo[💾 Spring Data JPA <br/> Repositories]:::backend
    DB[(🗄️ Database <br/> H2 / PostgreSQL)]:::db

    %% Connections
    UI -->|HTTP Requests| Controller
    Controller -->|DTOs| Service
    Service -->|AI Tasks| Agent
    Agent -->|Fetch Context| RAG
    Agent -->|Generate Quiz| LLM
    Service -->|Entities| Repo
    Repo -->|SQL| DB
    
    %% AI Flow
    RAG -.->|Context| Agent
    LLM -.->|Response| Agent
```

### 🧩 Component Breakdown
1. **Frontend**: Thymeleaf templates providing a dynamic, responsive UI.
2. **Core Backend**: Spring Boot providing RESTful and MVC endpoints.
3. **AI Agent Layer**: The brain of the platform. It evaluates the student's history, decides on quiz difficulty, queries the RAG engine for relevant course snippets, and prompts the LLM to generate targeted questions.
4. **Data Persistence**: Managed via Spring Data JPA, supporting both H2 (for dev/testing) and PostgreSQL (for production).

---

## 👥 Role-Based Access Control (RBAC)

The platform is strictly segmented to ensure data privacy and pedagogical integrity.

| Feature | 👑 Admin (`ROLE_ADMIN`) | 👨‍🏫 Teacher (`ROLE_TEACHER`) | 🎓 Student (`ROLE_STUDENT`) |
|---------|:---:|:---:|:---:|
| **Global Course Management** | ✅ | ❌ | ❌ |
| **Create & Publish Courses** | ✅ | ✅ | ❌ |
| **Trigger RAG Indexing** | ✅ | ✅ | ❌ |
| **Manage Students** | ✅ (All) | ✅ (Enrolled only) | ❌ |
| **Access Enrolled Courses** | ❌ | ❌ | ✅ |
| **Generate Smart Quizzes** | ❌ | ❌ | ✅ |

---

## ⚙️ Tech Stack

- **Backend Core**: Java 17, Spring Boot 3.3.0
- **Security**: Spring Security, BCrypt Password Encoding
- **Database**: H2 Database (Runtime), PostgreSQL support
- **Templating**: Thymeleaf, Thymeleaf Layout Dialect
- **AI Integration**: Custom Agentic AI Layer, LLM integration, Document parsing (PDFBox, POI)
- **Build Tool**: Maven

---

## 🚀 Getting Started

### 1. Prerequisites
- Java 17 or higher
- Maven 3.8+
- Docker (optional, for external LLM services or DBs)

### 2. Installation & Running

Clone the repository and run the application using Maven:

```bash
# Clone the repository
git clone https://github.com/your-username/AGENT_PROJECT.git
cd AGENT_PROJECT

# Build and run
./mvnw clean install
./mvnw spring-boot:run
```

The application will start on `http://localhost:8080`.

### 3. Default Credentials
If running with the initial seeded database:
- **Admin**: `admin` / `password`
- **Teacher**: `teacher1` / `password`
- **Student**: `student1` / `password`

*(Note: Passwords should be changed in a production environment.)*

---

## 🧠 The AI Generation Flow

Curious how the AI generates a quiz? Here is the lifecycle:

1. **Request**: The student requests a quiz for a specific course.
2. **Context Retrieval**: The `Agent` asks the `RAG Engine` to fetch relevant course material.
3. **Prompt Engineering**: The `Agent` builds a sophisticated prompt combining the student's level and the retrieved context.
4. **Generation**: The `LLM Client` streams back a JSON containing questions, correct answers, distractors, and pedagogical explanations.
5. **Delivery**: The Backend parses this JSON, saves it to the DB, and serves an interactive form to the student!

---

*Built with ❤️ for the future of education.*
