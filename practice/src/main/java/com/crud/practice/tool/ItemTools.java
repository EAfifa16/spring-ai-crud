package com.crud.practice.tool;

import com.crud.practice.model.Item;
import com.crud.practice.service.ItemService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ItemTools{

    private final ItemService itemService;

    public ItemTools(ItemService itemService) {
        this.itemService = itemService;
    }

    @Tool(description = "Get all products available in the database, including their names, prices and quantities")
    public List<Item> getAllItems() {
        return itemService.getAllItem();
        }

    @Tool(description = "Find a product using its database ID")
    public Item getItemById(Long itemId) {
        return itemService.getItem(itemId);
    }

}
