package com.example.demo.Services;

import java.util.List;
import java.util.Map;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

@Service
public class ChromaSemanticService {

    private final VectorStore vectorStore;

    public ChromaSemanticService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public List<Document> indexAndSearch() {

        // 1. Create documents
        List<Document> docs = List.of(
            new Document("id1",
                "In this document, we'll talk all about big cats. Tigers, mountain lions...",
                Map.of()),

            new Document("id2",
                "In this document we'll discuss the solar system: moons, planets...",
                Map.of()),

            new Document("id3",
                "The internal combustion engine was a groundbreaking invention that paved the way for the modern automobile.",
                Map.of()),

            new Document("id4",
                "The North Pole is among the coldest places on the planet, home to polar bears...",
                Map.of())
        );

        // 2. Store documents and generate embeddings
        vectorStore.add(docs);

        // 3. Semantic search
        SearchRequest request = SearchRequest.builder()
            .query("animals living in freezing regions")
            .topK(1)
            .build();

        return vectorStore.similaritySearch(request);
    }
}
