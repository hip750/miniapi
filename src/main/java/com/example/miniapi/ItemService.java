package com.example.miniapi;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ItemService {
    private final ItemRepository repo;
    public ItemService(ItemRepository repo) { this.repo = repo; }

    public List<ItemEntity> list() { return repo.findAll(); }
    public ItemEntity create(String name) { return repo.save(new ItemEntity(name)); }
    public ItemEntity get(long id) { return repo.findById(id).orElse(null); }
    public ItemEntity update(long id, String name) {
        return repo.findById(id).map(e -> { e.setName(name); return e; }).orElse(null);
    }
    public boolean delete(long id) { if (!repo.existsById(id)) return false; repo.deleteById(id); return true; }
}
