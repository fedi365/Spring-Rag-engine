package com.example.demo.Services;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

@Service
public class RagService {

    private static final String SYSTEM_PROMPT = """
            Tu réponds uniquement à partir du contexte fourni.
            Si le contexte ne contient pas la réponse, réponds exactement : Je ne sais pas.
            Réponds dans la langue de la question, de façon courte et précise.
            """;

    private final VectorStore vectorStore;
    private final ChatClient chatClient;

    public RagService(VectorStore vectorStore, ChatClient.Builder chatClientBuilder) {
        this.vectorStore = vectorStore;
        this.chatClient = chatClientBuilder
                .defaultSystem(SYSTEM_PROMPT)
                .build();
    }

    public String ask(String question) {

        // 1. Recherche des passages les plus proches de la question
        List<Document> docs = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(question)
                        .topK(3)
                        .build());

        if (docs.isEmpty()) {
            return "Je ne sais pas.";
        }

        // 2. Assemblage du contexte
        String context = docs.stream()
                .map(Document::getText)
                .collect(Collectors.joining("\n---\n"));

        // 3. Appel du LLM
        return chatClient.prompt()
                .user(u -> u
                        .text("Contexte :\n{context}\n\nQuestion : {question}")
                        .param("context", context)
                        .param("question", question))
                .call()
                .content();
    }
}