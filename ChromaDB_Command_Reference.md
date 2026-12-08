# ChromaDB – Command Reference

## 1. Introduction

**ChromaDB** est une base de données vectorielle (*Vector Database*) utilisée pour stocker, organiser et rechercher des embeddings.

Dans un projet RAG (Retrieval-Augmented Generation), ChromaDB permet de :
- Stocker les embeddings des documents.
- Associer les embeddings à leurs textes originaux.
- Conserver des métadonnées.
- Effectuer des recherches sémantiques (*Semantic Search*).
- Retrouver les passages pertinents pour enrichir le contexte envoyé au LLM.

---

## 2. Installation

```bash
pip install chromadb
```

Vérifier l'installation :

```bash
pip show chromadb
```

Mettre à jour ChromaDB :

```bash
pip install --upgrade chromadb
```

---

## 3. Start ChromaDB Server

### Démarrer le serveur

```bash
chroma run --path ./chroma_db
chroma run --host 127.0.0.1 --path ./chroma_db --port 8000
```

**Explication :**
- `chroma run` : démarre le serveur ChromaDB.
- `--path` : définit le répertoire où les données seront persistées.
- `./chroma_db` : dossier local de stockage.

Par défaut, le serveur utilise généralement :

```text
http://localhost:8000
```

### Démarrer sur un port spécifique

```bash
chroma run --path ./chroma_db --port 8000
```

### Afficher l'aide

```bash
chroma run --help
```

---

## 4. Python Client

### A. Persistent Client

Utiliser un client local avec persistance des données :

```python
import chromadb

client = chromadb.PersistentClient(
    path="./chroma_db"
)
```

**Explication :**
- `PersistentClient` : crée un client qui sauvegarde les données sur le disque.
- `path` : indique le répertoire de stockage.

Les données restent disponibles après l'arrêt du programme.

### B. HTTP Client

Se connecter à un serveur ChromaDB déjà démarré :

```python
client = chromadb.HttpClient(
    host="localhost",
    port=8000
)
```

**Différence :**

| PersistentClient | HttpClient |
|---|---|
| Stockage local | Connexion à un serveur |
| Pas besoin de serveur séparé | Serveur ChromaDB nécessaire |
| Idéal pour développement local | Adapté à une architecture client-serveur |

---

## 5. Collections Management

Une collection est un conteneur qui regroupe les documents, leurs embeddings et leurs métadonnées.

### A. Create Collection

```python
collection = client.create_collection(
    name="documents"
)
```

Créer une collection avec une configuration de distance :

```python
collection = client.create_collection(
    name="documents",
    metadata={"hnsw:space": "cosine"}
)
```

Mesures de distance possibles :
- `cosine` : distance cosinus.
- `l2` : distance euclidienne au carré.
- `ip` : distance basée sur le produit scalaire.

### B. Get Existing Collection

```python
collection = client.get_collection(
    name="documents"
)
```

Récupère une collection existante.

### C. Get or Create Collection

```python
collection = client.get_or_create_collection(
    name="documents"
)
```

Récupère la collection si elle existe, sinon la crée.

### D. List Collections

```python
collections = client.list_collections()

print(collections)
```

Affiche les collections disponibles.

### E. Delete Collection

```python
client.delete_collection(
    name="documents"
)
```

Supprime complètement la collection et ses données.

---

## 6. Insert Data

### A. Add Documents

```python
collection.add(
    ids=["doc1", "doc2"],
    documents=[
        "Spring Boot is a Java framework.",
        "ChromaDB is a vector database."
    ]
)
```

ChromaDB peut générer automatiquement les embeddings si une fonction d'embedding est configurée pour la collection.

### B. Add Documents with Metadata

```python
collection.add(
    ids=["doc1", "doc2"],
    documents=[
        "Spring Boot is a Java framework.",
        "ChromaDB is a vector database."
    ],
    metadatas=[
        {"category": "java"},
        {"category": "database"}
    ]
)
```

Les métadonnées permettent de filtrer les résultats.

### C. Add Precomputed Embeddings

```python
collection.add(
    ids=["doc1", "doc2"],
    embeddings=[
        [0.12, 0.45, 0.78],
        [0.22, 0.55, 0.88]
    ],
    documents=[
        "Document one",
        "Document two"
    ]
)
```

**Important :** les vecteurs ci-dessus sont uniquement des exemples. En production, ils doivent provenir d'un véritable modèle d'embedding et avoir tous la même dimension.

---

## 7. Update and Upsert

### Update

Modifier un document existant :

```python
collection.update(
    ids=["doc1"],
    documents=["Updated document content"]
)
```

### Upsert

Ajouter un document s'il n'existe pas ou mettre à jour celui qui existe :

```python
collection.upsert(
    ids=["doc1"],
    documents=["New document content"]
)
```

**Différence :**

| add() | update() | upsert() |
|---|---|---|
| Ajoute de nouveaux IDs | Modifie des IDs existants | Ajoute ou modifie |
| Échec si ID déjà présent | Ne crée pas un ID absent | Fonctionnement combiné |

---

## 8. Search and Query

### A. Semantic Search

```python
results = collection.query(
    query_texts=["What is a Java framework?"],
    n_results=3
)

print(results)
```

ChromaDB :
1. Transforme la question en embedding.
2. Compare cet embedding aux vecteurs stockés.
3. Retourne les documents les plus proches.

### B. Search with Precomputed Embedding

```python
results = collection.query(
    query_embeddings=[[0.12, 0.45, 0.78]],
    n_results=3
)
```

Utile lorsque l'embedding est généré par un modèle externe.

### C. Filter by Metadata

```python
results = collection.query(
    query_texts=["Java framework"],
    n_results=5,
    where={"category": "java"}
)
```

Recherche uniquement dans les documents dont la catégorie est `java`.

### D. Filter by Document Content

```python
results = collection.query(
    query_texts=["Java framework"],
    n_results=5,
    where_document={"$contains": "Spring"}
)
```

Filtre les documents contenant le mot `Spring`.

---

## 9. Retrieve and Inspect Data

### A. Get All Records

```python
results = collection.get()
```

Récupère les enregistrements de la collection.

### B. Get Specific IDs

```python
results = collection.get(
    ids=["doc1", "doc2"]
)
```

### C. Get Collection Count

```python
count = collection.count()

print(count)
```

Retourne le nombre d'enregistrements.

### D. Delete Records

```python
collection.delete(
    ids=["doc1"]
)
```

Supprime les enregistrements identifiés par leurs IDs.

---

## 10. RAG Workflow with ChromaDB

Voici le fonctionnement général d'un système RAG utilisant ChromaDB :

```text
          DOCUMENTS
              |
              v
       Document Loading
              |
              v
        Text Splitting
              |
              v
      Embedding Model
              |
              v
         ChromaDB
       (Vector Store)
              |
              |
USER QUESTION
      |
      v
Embedding Model
      |
      v
  Query Embedding
      |
      v
   ChromaDB Search
      |
      v
 Relevant Documents
      |
      v
  Context + Question
      |
      v
       LLM
      |
      v
   Final Answer
```

**À retenir :**

- Embedding Model : transforme le texte en vecteurs.
- ChromaDB : stocke et recherche les vecteurs.
- Retriever : récupère les passages pertinents.
- LLM : utilise le contexte pour générer une réponse.

---

## 11. Quick Reference

| Command | Description |
|---|---|
| `pip install chromadb` | Installer ChromaDB |
| `chroma run --path ./chroma_db` | Démarrer le serveur |
| `client.list_collections()` | Lister les collections |
| `client.create_collection()` | Créer une collection |
| `client.get_collection()` | Récupérer une collection |
| `client.get_or_create_collection()` | Récupérer ou créer |
| `client.delete_collection()` | Supprimer une collection |
| `collection.add()` | Ajouter des données |
| `collection.update()` | Modifier des données |
| `collection.upsert()` | Ajouter ou modifier |
| `collection.query()` | Recherche vectorielle |
| `collection.get()` | Récupérer des données |
| `collection.count()` | Compter les éléments |
| `collection.delete()` | Supprimer des éléments |

---

**Documentation officielle :** https://docs.trychroma.com/