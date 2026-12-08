
import chromadb

# Connexion au serveur ChromaDB existant
client = chromadb.HttpClient(
    host="127.0.0.1",
    port=8000,
    tenant="SpringAiTenant",
    database="SpringAiDatabase"
)

# Récupérer la collection
collection = client.get_collection(
    name="cosine_collection"
)

# Récupérer les documents et embeddings
data = collection.get(
    include=[
        "documents",
        "metadatas",
        "embeddings"
    ]
)

# Afficher les résultats
for i, doc_id in enumerate(data["ids"]):
    embedding = data["embeddings"][i]

    print("\n----------------------------")
    print("ID:", doc_id)
    print("TEXT:", data["documents"][i])
    print("DIMENSION:", len(embedding))
    print("VECTOR:", embedding)
