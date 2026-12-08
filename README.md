# Spring RAG Engine

API REST de démonstration d’un moteur **RAG (Retrieval-Augmented Generation)**. Le projet associe Spring Boot et Spring AI à ChromaDB pour rechercher des passages pertinents dans une base vectorielle, puis à un modèle de langage OpenRouter pour répondre à une question à partir de ces passages.

## Fonctionnalités

- Recherche sémantique de documents enregistrés dans ChromaDB.
- Génération de réponses contextualisées à partir des trois passages les plus proches.
- Réponse de repli `Je ne sais pas.` lorsque la recherche ne retourne aucun document.
- Configuration des modèles d’embedding et de chat via OpenRouter.
- Endpoint de démonstration pour indexer des documents d’exemple et tester une recherche ChromaDB.

> **Périmètre actuel :** l’API de question-réponse est disponible, mais le projet ne propose pas encore d’endpoint d’import de documents. Les exemples indexés par `/api/chroma/test` sont définis dans le code.

## Architecture

```text
Question utilisateur
        |
        v
API Spring Boot (/api/rag/ask)
        |
        v
Recherche de similarité dans ChromaDB
        |
        v
Passages pertinents + question
        |
        v
Modèle de chat OpenRouter
        |
        v
Réponse
```

Les embeddings et le modèle de chat sont configurés dans `src/main/resources/application.yaml`. La collection ChromaDB utilisée par défaut est `cosine_collection`.

## Technologies

- Java 21
- Spring Boot 4.2
- Spring AI 2.1
- ChromaDB
- OpenRouter (API compatible OpenAI)
- Maven Wrapper

## Prérequis

- JDK 21
- Python 3 et `pip` (pour démarrer le serveur ChromaDB avec le script fourni)
- Une clé API OpenRouter
- Git Bash ou un shell Bash pour exécuter `start-chroma.sh`

## Configuration

À la racine du projet, créez un fichier `.env` :

```dotenv
OPENROUTER_API_KEY=votre_cle_openrouter

# Facultatif : par défaut, la clé ci-dessus sert aussi au modèle de chat.
OPENROUTER_CHAT_API_KEY=votre_cle_chat
```

Le fichier `.env` est chargé par Spring au démarrage et est ignoré par Git. **Ne publiez jamais vos clés API** et ne les ajoutez pas au dépôt.

## Lancement en local

### 1. Démarrer ChromaDB

Depuis un terminal Bash à la racine du projet :

```bash
bash start-chroma.sh
```

Le script prépare l’environnement Python local si nécessaire, installe ChromaDB, puis démarre le serveur sur `http://localhost:8000`. Les données sont stockées dans `chroma_data/`.

### 2. Démarrer l’API Spring Boot

Dans un second terminal PowerShell, à la racine du projet :

```powershell
.\mvnw.cmd spring-boot:run
```

L’API Spring Boot démarre par défaut sur `http://localhost:8080`.

## Endpoints

### Poser une question

```http
GET /api/rag/ask?q=Votre question
```

Exemple :

```bash
curl.exe --get "http://localhost:8080/api/rag/ask" --data-urlencode "q=Quels animaux vivent dans les régions froides ?"
```

Le service recherche les trois documents les plus similaires dans ChromaDB et transmet leur contenu avec la question au modèle de chat. Si aucun document n’est trouvé, il renvoie `Je ne sais pas.`.

### Tester l’indexation et la recherche ChromaDB

```http
GET /api/chroma/test
```

Exemple :

```bash
curl.exe "http://localhost:8080/api/chroma/test"
```

Cet endpoint ajoute quatre documents d’exemple à la base vectorielle et recherche le document le plus proche de la requête intégrée au service. Il sert à vérifier l’intégration ChromaDB ; il ne remplace pas un endpoint d’ingestion de documents.

## Tests

Exécutez les tests avec le Maven Wrapper :

```powershell
.\mvnw.cmd test
```

## Structure du projet

```text
src/
└── main/
    ├── java/com/example/demo/
    │   ├── controller/       # Endpoints REST
    │   └── Services/         # RAG et recherche sémantique
    └── resources/
        └── application.yaml  # Configuration Spring AI et ChromaDB
start-chroma.sh               # Démarrage local de ChromaDB
pom.xml                       # Dépendances et configuration Maven
```

## Améliorations possibles

- Ajouter un endpoint pour importer, mettre à jour et supprimer des documents.
- Ajouter un pipeline de découpage des documents en passages avant indexation.
- Ajouter des tests d’intégration couvrant les endpoints et les dépendances externes.
