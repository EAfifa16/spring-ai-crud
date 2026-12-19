package com.crud.practice.controller;

import com.crud.practice.model.Item;
import com.crud.practice.service.ItemServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/item")
public class ItemController {

    @Autowired
    ItemServiceImpl itemServiceImpl;

    @PostMapping("/add")
    public Item addItem(@RequestBody Item item){
        return itemServiceImpl.addItem(item);
    }
    @DeleteMapping("/delete/{itemId}")
    public void deleteItem(@PathVariable Long itemId){
        itemServiceImpl.deleteItem(itemId);
    }
    @PutMapping("/update/{itemId}")
    public Item updatedItem(@PathVariable Long itemId, @RequestBody Item item){
        return itemServiceImpl.updateItem(itemId, item);
    }
    @GetMapping("/getById/{itemId}")
    public Item getItem(@PathVariable Long itemId){
        return itemServiceImpl.getItem(itemId);
    }
    @GetMapping("/getAll")
    public List<Item> getAllItem(){
        return itemServiceImpl.getAllItem();
    }
}
