package com.example.miniapi;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/v1/items")
@Validated
public class ItemController {
    private final Map<Long, Item> db = new ConcurrentHashMap<>();
    private final AtomicLong seq = new AtomicLong(1);

    public record CreateReq(@NotBlank String name) {}
    public record UpdateReq(@NotBlank String name) {}

    @GetMapping
    public Collection<Item> list() {
        return db.values();
    }

    @PostMapping
    public ResponseEntity<Item> create(@Valid @RequestBody CreateReq req) {
        long id = seq.getAndIncrement();
        Item it = new Item(id, req.name());
        db.put(id, it);
        return ResponseEntity.ok(it);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Item> get(@PathVariable long id) {
        Item it = db.get(id);
        return (it == null) ? ResponseEntity.notFound().build() : ResponseEntity.ok(it);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Item> update(@PathVariable long id, @Valid @RequestBody UpdateReq req) {
        if (!db.containsKey(id)) return ResponseEntity.notFound().build();
        Item it = new Item(id, req.name());
        db.put(id, it);
        return ResponseEntity.ok(it);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable long id) {
        return (db.remove(id) == null) ? ResponseEntity.notFound().build() : ResponseEntity.noContent().build();
    }
}
