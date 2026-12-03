
package com.example.demo.controller;

import java.util.List;

import org.springframework.ai.document.Document;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.Services.ChromaSemanticService;

@RestController
@RequestMapping("/api/chroma")
public class ChromaController {

    private final ChromaSemanticService chromaSemanticService;

    public ChromaController(ChromaSemanticService chromaSemanticService) {
        this.chromaSemanticService = chromaSemanticService;
    }

    @GetMapping("/test")
    public List<Document> testSearch() {
        return chromaSemanticService.indexAndSearch();
    }
}
