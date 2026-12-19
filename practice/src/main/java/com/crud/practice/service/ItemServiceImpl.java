package com.crud.practice.service;

import com.crud.practice.model.Item;
import com.crud.practice.repository.ItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ItemServiceImpl implements ItemService {
    @Autowired
    ItemRepository itemRepository;

    @Override
    public Item addItem(Item item) {
        Item responseBody= itemRepository.save(item);
        return responseBody;
    }

    @Override
    public void deleteItem(Long itemId) {
        Item item = itemRepository.findById(itemId).orElseThrow();
        itemRepository.delete(item);
    }

    @Override
    public Item updateItem(Long itemId, Item item) {
        Item responseBody = itemRepository.findById(itemId)
                .map(existingItem -> {
                    existingItem.setItemPrice(item.getItemPrice());
                    return itemRepository.save(existingItem);
                })
                .orElseGet(() -> {
                    item.setItemId(itemId);
                    return itemRepository.save(item);
                });
        return responseBody;
    }

    @Override
    public Item getItem(Long itemId) {
        Item responseBody = itemRepository.findById(itemId).orElseThrow();
        return responseBody;
    }

    @Override
    public List<Item> getAllItem() {
        List<Item> responseBody = itemRepository.findAll();
        return responseBody;
    }

}
