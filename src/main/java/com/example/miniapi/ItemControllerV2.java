package com.example.miniapi;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v2/items")
@Validated
public class ItemControllerV2 {
    private final ItemService service;
    public ItemControllerV2(ItemService service) { this.service = service; }

    public record CreateReq(@NotBlank String name) {}
    public record UpdateReq(@NotBlank String name) {}
    public record ItemDto(long id, String name) {}

    private static ItemDto dto(ItemEntity e){ return new ItemDto(e.getId(), e.getName()); }

    @GetMapping
    public List<ItemDto> list() {
        return service.list().stream().map(ItemControllerV2::dto).toList();
    }

    @PostMapping
    public ResponseEntity<ItemDto> create(@Valid @RequestBody CreateReq req) {
        return ResponseEntity.ok(dto(service.create(req.name())));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ItemDto> get(@PathVariable long id) {
        var e = service.get(id);
        return (e == null) ? ResponseEntity.notFound().build() : ResponseEntity.ok(dto(e));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ItemDto> update(@PathVariable long id, @Valid @RequestBody UpdateReq req) {
        var e = service.update(id, req.name());
        return (e == null) ? ResponseEntity.notFound().build() : ResponseEntity.ok(dto(e));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable long id) {
        return service.delete(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
