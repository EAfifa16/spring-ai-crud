package com.crud.practice.service;

import com.crud.practice.model.Item;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface ItemService {
    Item addItem(Item item);
    void deleteItem(Long itemId);
    Item updateItem(Long itemId, Item item);
    Item getItem(Long itemId);
    List<Item> getAllItem();
}
