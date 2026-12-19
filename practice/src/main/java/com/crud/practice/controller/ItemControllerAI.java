
package com.crud.practice.controller;

import com.crud.practice.service.ItemAgentService;
import com.crud.practice.service.ItemServiceRag;
import com.crud.practice.service.ItemServiceAI;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/ai/item")
public class ItemControllerAI {

    private final ItemServiceAI itemServiceAI;
    private final ItemServiceRag itemServiceRag;
    private final ItemAgentService itemAgentService;

    public ItemControllerAI(
            ItemServiceAI itemServiceAI,
            ItemServiceRag itemServiceRag,
            ItemAgentService itemAgentService) {

        this.itemServiceAI = itemServiceAI;
        this.itemServiceRag = itemServiceRag;
        this.itemAgentService = itemAgentService;
    }

    // Normal AI query
    @PostMapping("/query")
    public String askAI(@RequestBody Map<String, String> request) {

        String query = request.get("query");

        return itemServiceAI.queryAboutItems(query);
    }

    // Generate item description
    @GetMapping("/description/{id}")
    public String generateDescription(@PathVariable Long id) {

        return itemServiceAI.generateDescription(id);
    }

    // AI query using Java tools
    @PostMapping("/tool/ask")
    public String askToolAI(@RequestBody Map<String, String> request) {

        String query = request.get("query");

        return itemServiceAI.askAIUsingTools(query);
    }

    // Index items into vector store
    @PostMapping("/rag/index")
    public String indexItems() {

        return itemServiceRag.indexItems();
    }

    // Ask questions using RAG
    @PostMapping("/rag/ask")
    public String askRag(@RequestBody Map<String, String> request) {

        String query = request.get("query");

        return itemServiceRag.askRag(query);
    }

    // AI Agent: coordinates Java tools, MCP and RAG
    @PostMapping("/agent/ask")
    public AgentResponse askAgent(@RequestBody AgentRequest request) {

        if (request == null ||
                request.query() == null ||
                request.query().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Query cannot be empty"
            );
        }

        String response = itemAgentService.executeTask(request.query());

        return new AgentResponse(response);
    }

    // Agent request structure
    public record AgentRequest(String query) {}

    // Agent response structure
    public record AgentResponse(String response) {}
}
