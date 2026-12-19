package com.crud.practice.service;

import com.crud.practice.model.Item;
import org.springframework.ai.document.Document;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ItemServiceRag {

    private final ItemService itemService;
    private final VectorStore vectorStore;
    private final ChatClient chatClient;

    public ItemServiceRag(
            ItemService itemService,
            VectorStore vectorStore,
            ChatClient.Builder chatClientBuilder) {

        this.itemService = itemService;
        this.vectorStore = vectorStore;
        this.chatClient = chatClientBuilder.build();
    }

    // Store product information as embeddings
    public String indexItems() {

        List<Item> items = itemService.getAllItem();
        if (items.isEmpty()) {
            return "No items available in database.";
        }

        List<Document> documents = items.stream()
                .map(item -> new Document("""
                        Product Name: %s
                        Product Price: %s
                        Available Quantity: %d
                        """.formatted(
                        item.getItemName(),
                        item.getItemPrice(),
                        item.getItemCount()
                )))
                .collect(Collectors.toList());

        vectorStore.add(documents);

        return documents.size() + " products indexed successfully.";
    }

    // Search relevant products and generate an answer
    public String askRag(String query) {

        List<Document> documents = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(query)
                        .topK(3)
                        .build()
        );

        if (documents.isEmpty()) {
            return "No relevant product information found.";
        }

        String context = documents.stream()
                .map(Document::getText)
                .collect(Collectors.joining("\n"));

        return chatClient.prompt()
                .system("""
                        You are an intelligent product assistant.

                        Answer using only the supplied product information.
                        Never invent product names, prices or quantities.
                        If information is unavailable, say so.
                        """)
                .user("""
                        Product information:
                        %s

                        User question:
                        %s
                        """.formatted(context, query))
                .call()
                .content();
    }
}
