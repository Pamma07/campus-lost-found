package com.campus.lostfound.service;

import com.campus.lostfound.dto.Dtos.*;
import com.campus.lostfound.model.*;
import com.campus.lostfound.repo.*;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ItemService {
    private final ItemRepository items;
    private final ClaimRepository claims;
    private final UserRepository users;

    public ItemService(ItemRepository items, ClaimRepository claims, UserRepository users) {
        this.items = items; this.claims = claims; this.users = users;
    }

    public User currentUser(String email) {
        return users.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
    }

    @Transactional(readOnly = true)
    public List<ItemResponse> search(ItemType type, ItemStatus status, String q) {
        String query = (q == null || q.isBlank()) ? null : q.trim();
        return items.search(type, status, query, Sort.by(Sort.Direction.DESC, "createdAt"))
                .stream().map(ItemResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ItemResponse get(Long id) { return ItemResponse.from(find(id)); }

    @Transactional(readOnly = true)
    public List<ItemResponse> mine(String email) {
        return items.findByReporterIdOrderByCreatedAtDesc(currentUser(email).getId())
                .stream().map(ItemResponse::from).toList();
    }

    @Transactional
    public ItemResponse create(String email, ItemRequest r) {
        Item i = new Item();
        apply(i, r);
        i.setReporter(currentUser(email));
        return ItemResponse.from(items.save(i));
    }

    @Transactional
    public ItemResponse update(String email, Long id, ItemRequest r) {
        Item i = find(id);
        requireOwnerOrAdmin(email, i);
        apply(i, r);
        return ItemResponse.from(i);
    }

    @Transactional
    public void delete(String email, Long id) {
        Item i = find(id);
        requireOwnerOrAdmin(email, i);
        claims.deleteByItemId(id);
        items.delete(i);
    }

    public Item find(Long id) {
        return items.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not found"));
    }

    public void requireOwnerOrAdmin(String email, Item item) {
        User u = currentUser(email);
        boolean owner = item.getReporter().getId().equals(u.getId());
        if (!owner && u.getRole() != Role.ADMIN)
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not allowed");
    }

    private void apply(Item i, ItemRequest r) {
        i.setTitle(r.title().trim());
        i.setDescription(r.description());
        i.setCategory(r.category());
        i.setLocation(r.location());
        i.setEventDate(r.eventDate());
        i.setType(r.type());
        i.setImageUrl(r.imageUrl());
    }
}
