
package com.crud.practice.service;

import com.crud.practice.model.Item;
import com.crud.practice.repository.ItemRepository;
import com.crud.practice.tool.ItemTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ItemServiceAI {

    private final ChatClient chatClient;
    private final ItemRepository itemRepository;
    private final ItemTools itemTools;

    // Constructor injection
    public ItemServiceAI(
            ChatClient.Builder chatClientBuilder,
            ItemRepository itemRepository,
            ItemTools itemTools) {

        this.chatClient = chatClientBuilder.build();
        this.itemRepository = itemRepository;
        this.itemTools = itemTools;
    }

    // Direct AI call, without using tools
    public String queryAboutItems(String query) {

        List<Item> items = itemRepository.findAll();

        String itemDetails = items.stream()
                .map(item -> """
                    Item Name: %s
                    Item Price: %s
                    Available Quantity: %d
                    """.formatted(
                        item.getItemName(),
                        item.getItemPrice(),
                        item.getItemCount()
                ))
                .collect(Collectors.joining("\n"));

        String prompt = """
            You are an intelligent product assistant.

            Answer questions using only these database records.

            Available items:
            %s

            User query:
            %s

            Instructions:
            1. Answer based on the supplied item records.
            2. Do not invent item names or prices.
            3. If information is unavailable, say so.
            4. Keep answers clear and simple.
            """.formatted(itemDetails, query);

        return chatClient.prompt()
                .user(prompt)
                .call()
                .content();
    }

    // Generate product description
    public String generateDescription(Long itemId) {

        Item item = itemRepository.findById(itemId)
                .orElseThrow(() ->
                        new RuntimeException("Item not found: " + itemId));

        String prompt = """
                Generate a professional product description using
                only the information provided below.

                Product Name: %s
                Product Price: %s
                Available Quantity: %d

                Rules:
                1. Do not assume or invent ingredients.
                2. Do not invent product features or benefits.
                3. Do not claim certifications or suitability.
                4. If information is unavailable, do not mention it.
                5. Create an attractive but factual description.
                """.formatted(
                item.getItemName(),
                item.getItemPrice(),
                item.getItemCount()
        );

        System.out.println("Item: " + item);

        return chatClient.prompt()
                .system("You are a professional product description writer.")
                .user(prompt)
                .call()
                .content();
    }

    // AI call using tools
    public String askAIUsingTools(String query) {

        return chatClient.prompt()
                .system("""
                        You are an AI product management assistant.

                        Use the available tools to retrieve
                        actual product information.

                        Never invent product IDs, names or prices.

                        If a product is not found, clearly
                        inform the user.
                        """)
                .user(query)
                .tools(itemTools)
                .call()
                .content();
    }
}
