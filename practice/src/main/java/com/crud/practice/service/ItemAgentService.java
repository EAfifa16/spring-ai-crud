
package com.crud.practice.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import com.crud.practice.tool.ItemTools;

@Service
public class ItemAgentService {

    private final ChatClient chatClient;
    private final VectorStore vectorStore;

    public ItemAgentService(
            ChatClient.Builder chatClientBuilder,
            ItemTools itemTools,
            SyncMcpToolCallbackProvider mcpTools,
            VectorStore vectorStore) {

        this.vectorStore = vectorStore;

        // Register Java tools and MCP tools with the AI agent.
        this.chatClient = chatClientBuilder
                .defaultTools(itemTools, mcpTools)
                .build();
    }

    public String executeTask(String query) {

        // STEP 1: Search the vector store for relevant documents.
        List<Document> documents = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(query)
                        .topK(3)
                        .build()
        );

        // STEP 2: Extract the retrieved document contents.
        String ragContext = documents.stream()
                .map(Document::getText)
                .collect(Collectors.joining("\n\n"));

        // STEP 3: Handle empty RAG results.
        if (ragContext.isBlank()) {
            ragContext = "No relevant information found in the knowledge base.";
        }

        // STEP 4: Define the agent's responsibilities.
        String systemPrompt = """
                You are an AI agent for an Item Management application.

                You have access to the following capabilities:

                1. Java ItemTools:
                   Use these tools for database-related item operations.
                   The tools access data through ItemService.

                2. MCP Filesystem:
                   Use MCP tools for listing, reading and inspecting
                   files inside the configured workspace.

                3. RAG:
                   Use the retrieved knowledge context to answer
                   questions about indexed documents.

                Rules:
                - Use the appropriate tool when the user's task requires it.
                - Never invent database records or file contents.
                - Do not claim a tool operation succeeded unless it did.
                - If a tool fails, explain the failure.
                - Use retrieved RAG information when relevant.

                Retrieved RAG context:
                """ + ragContext;

        // STEP 5: Send the task to the AI agent.
        return chatClient.prompt()
                .system(systemPrompt)
                .user(query)
                .call()
                .content();
    }
}
