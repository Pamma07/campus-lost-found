package com.campus.lostfound.web;

import com.campus.lostfound.dto.Dtos.*;
import com.campus.lostfound.model.ItemStatus;
import com.campus.lostfound.model.ItemType;
import com.campus.lostfound.service.ClaimService;
import com.campus.lostfound.service.FileStorageService;
import com.campus.lostfound.service.ItemService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ItemController {
    private final ItemService items;
    private final ClaimService claims;
    private final FileStorageService storage;

    public ItemController(ItemService items, ClaimService claims, FileStorageService storage) {
        this.items = items; this.claims = claims; this.storage = storage;
    }

    // ---- public
    @GetMapping("/items")
    public List<ItemResponse> list(@RequestParam(required = false) ItemType type,
                                   @RequestParam(required = false) ItemStatus status,
                                   @RequestParam(required = false) String q) {
        return items.search(type, status, q);
    }

    @GetMapping("/items/{id}")
    public ItemResponse get(@PathVariable Long id) { return items.get(id); }

    // ---- items (logged in)
    @PostMapping("/items")
    @ResponseStatus(HttpStatus.CREATED)
    public ItemResponse create(Authentication auth, @Valid @RequestBody ItemRequest r) {
        return items.create(auth.getName(), r);
    }

    @PutMapping("/items/{id}")
    public ItemResponse update(Authentication auth, @PathVariable Long id, @Valid @RequestBody ItemRequest r) {
        return items.update(auth.getName(), id, r);
    }

    @DeleteMapping("/items/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(Authentication auth, @PathVariable Long id) { items.delete(auth.getName(), id); }

    @PostMapping("/files")
    public Map<String, String> upload(@RequestParam("file") MultipartFile file) {
        return Map.of("url", storage.store(file));
    }

    @GetMapping("/me/items")
    public List<ItemResponse> myItems(Authentication auth) { return items.mine(auth.getName()); }

    // ---- claims
    @PostMapping("/items/{id}/claims")
    @ResponseStatus(HttpStatus.CREATED)
    public ClaimResponse claim(Authentication auth, @PathVariable Long id, @Valid @RequestBody ClaimRequest r) {
        return claims.create(auth.getName(), id, r);
    }

    @GetMapping("/items/{id}/claims")
    public List<ClaimResponse> itemClaims(Authentication auth, @PathVariable Long id) {
        return claims.forItem(auth.getName(), id);
    }

    @GetMapping("/me/claims")
    public List<ClaimResponse> myClaims(Authentication auth) { return claims.mine(auth.getName()); }

    @PutMapping("/claims/{id}/approve")
    public ClaimResponse approve(Authentication auth, @PathVariable Long id) {
        return claims.decide(auth.getName(), id, true);
    }

    @PutMapping("/claims/{id}/reject")
    public ClaimResponse reject(Authentication auth, @PathVariable Long id) {
        return claims.decide(auth.getName(), id, false);
    }
}
