# Plateforme pédagogique sécurisée avec IA générative (LLM + RAG + Agent IA)

## 1. Introduction

Ce projet consiste à concevoir et développer une **plateforme pédagogique intelligente et sécurisée** basée sur **Spring Boot**, intégrant des mécanismes avancés d’**intelligence artificielle générative**.

Contrairement aux plateformes LMS classiques, cette application automatise :

* la **génération de quiz QCM**,
* l’**adaptation de la difficulté**,
* l’**évaluation des apprentissages**,
* et la **validation progressive des cours**,

le tout sous le contrôle d’une **IA agentique** s’appuyant sur un **LLM enrichi par un système RAG**.

---

## 2. Objectifs pédagogiques

Ce mini-projet vise à :

* Maîtriser l’architecture d’une application **Spring Boot professionnelle**
* Implémenter une **sécurité robuste** avec Spring Security
* Concevoir une **logique métier claire et évolutive**
* Comprendre et intégrer :

  * un **LLM (Large Language Model)**,
  * un **RAG (Retrieval-Augmented Generation)**,
  * une **IA agentique décisionnelle**
* Développer une approche orientée **qualité logicielle et évolutivité**

---

## 3. Vue d’ensemble de l’architecture

### 3.1 Architecture globale

```
Frontend (Thymeleaf)
        ↓
Spring MVC Controllers
        ↓
Business Services
        ↓
IA Layer (Agent IA)
   ├── RAG Engine
   └── LLM Client
        ↓
Spring Data JPA
        ↓
Base de données (H2 / PostgreSQL)
```

### 3.2 Diagramme UML global

```plantuml
@startuml
package "Frontend" {
  class Thymeleaf
}
package "Backend" {
  class Controller
  class Service
  class AgentIA
  class RAGEngine
  class LLMClient
}
package "Database" {
  class JPARepository
  class H2_DB
}
Thymeleaf --> Controller
Controller --> Service
Service --> AgentIA
AgentIA --> RAGEngine
AgentIA --> LLMClient
Service --> JPARepository
JPARepository --> H2_DB
@enduml
```

---

## 4. Gestion des utilisateurs et sécurité

### 4.1 Types d’utilisateurs

La plateforme distingue trois rôles :

* **Administrateur (ROLE_ADMIN)** – gestion globale de la plateforme
* **Teacher (ROLE_TEACHER)** – création et publication de cours, gestion des étudiants sur leurs cours uniquement
* **Étudiant (ROLE_STUDENT)** – accès aux cours inscrits et génération de quiz

### 4.2 Authentification

* Authentification par **login / mot de passe**
* Mots de passe chiffrés (BCrypt)
* Gestion centralisée via **Spring Security**

### 4.3 Autorisation

| Fonctionnalité                  | ADMIN | TEACHER | STUDENT |
| ------------------------------- | ----- | ------- | ------- |
| Gestion globale des cours       | ✅     | ❌       | ❌       |
| Création / publication de cours | ✅     | ✅       | ❌       |
| Gestion globale des étudiants   | ✅     | ❌       | ❌       |
| Gestion des étudiants sur cours | ❌     | ✅       | ❌       |
| Accès aux cours inscrits        | ❌     | ❌       | ✅       |
| Génération de quiz              | ❌     | ❌       | ✅       |

### 4.4 Diagramme de classes des utilisateurs

```plantuml
@startuml
class User {
  - id: Long
  - username: String
  - password: String
  - role: Role
}
class Role {
  - name: String
}
User --> Role
@enduml
```

---

## 5. Fonctionnalités de l’administrateur

* Gestion globale des cours
* Gestion de tous les étudiants
* Publication de contenu
* Statistiques globales

## 6. Fonctionnalités du Teacher

* Création et publication de cours
* Gestion des étudiants sur leurs cours
* Déclenchement de l’indexation RAG pour leurs cours

## 7. Fonctionnalités de l’étudiant

* Accéder uniquement aux cours auxquels il est inscrit
* Consulter le contenu pédagogique
* Générer un quiz QCM intelligent
* Répondre via un **formulaire interactif**
* Consulter l’historique de ses tentatives

### 7.1 Diagramme de séquence – génération d’un quiz

```plantuml
@startuml
actor Student
participant "Frontend (Thymeleaf)" as Front
participant "Controller" as Ctrl
participant "Service" as Srv
participant "Agent IA" as Agent
participant "RAG Engine" as RAG
participant "LLM Client" as LLM
Student -> Front: Demande génération quiz
Front -> Ctrl: POST /quiz/generate
Ctrl -> Srv: generateQuiz(studentId, courseId)
Srv -> Agent: decideConfig(history)
Agent -> RAG: retrieveContext(courseId)
RAG --> Agent: context
Agent -> LLM: generateQuestions(context, config)
LLM --> Agent: questions
Agent --> Srv: quiz
Srv --> Ctrl: quiz
Ctrl --> Front: quiz interactif
@enduml
```

---

## 8. Génération intelligente des quiz (IA)

* **LLM** : génère questions, réponses plausibles, explications pédagogiques
* **RAG** : extrait le contexte depuis le cours pour éviter les hallucinations
* **IA agentique** : décide de la difficulté, durée et validation automatique

---

## 9. Modèle de données (simplifié)

### Diagramme UML – entités principales

```plantuml
@startuml
class User {
  - id: Long
  - username: String
  - password: String
  - role: Role
}
class Course {
  - id: Long
  - title: String
  - content: String
  - published: Boolean
  - teacherId: Long
}
class Enrollment {
  - id: Long
  - userId: Long
  - courseId: Long
}
class Quiz {
  - id: Long
  - courseId: Long
  - userId: Long
  - level: String
  - duration: int
  - score: float
  - createdAt: Date
}
class Question {
  - id: Long
  - quizId: Long
  - statement: String
  - explanation: String
}
class Choice {
  - id: Long
  - questionId: Long
  - text: String
  - correct: Boolean
}
User --> Enrollment
Enrollment --> Course
Course --> Quiz
Quiz --> Question
Question --> Choice
@enduml
```

---

## 10. Contraintes techniques

* Spring Boot
* Spring Security
* Spring Data JPA
* Thymeleaf
* Base H2 ou PostgreSQL
* LLM + RAG + Agent IA

---

## 11. Conclusion

La plateforme supporte désormais **trois rôles** (Admin, Teacher, Student), offrant :

* Sécurité fine-grainée
* Supervision agentique
* Interface interactive
* Gestion pédagogique adaptée

*Fin de la documentation avec trois rôles.*
