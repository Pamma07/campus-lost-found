package com.campus.lostfound.service;

import com.campus.lostfound.dto.Dtos.*;
import com.campus.lostfound.model.*;
import com.campus.lostfound.repo.ClaimRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ClaimService {
    private final ClaimRepository claims;
    private final ItemService itemService;

    public ClaimService(ClaimRepository claims, ItemService itemService) {
        this.claims = claims; this.itemService = itemService;
    }

    @Transactional
    public ClaimResponse create(String email, Long itemId, ClaimRequest r) {
        Item item = itemService.find(itemId);
        User user = itemService.currentUser(email);
        if (item.getStatus() == ItemStatus.RETURNED)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Item is already returned");
        if (item.getReporter().getId().equals(user.getId()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "You cannot claim your own post");
        if (claims.existsByItemIdAndClaimantId(itemId, user.getId()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "You already sent a claim for this item");
        Claim c = new Claim();
        c.setItem(item);
        c.setClaimant(user);
        c.setMessage(r.message().trim());
        return ClaimResponse.from(claims.save(c));
    }

    @Transactional(readOnly = true)
    public List<ClaimResponse> forItem(String email, Long itemId) {
        itemService.requireOwnerOrAdmin(email, itemService.find(itemId));
        return claims.findByItemIdOrderByCreatedAtDesc(itemId).stream().map(ClaimResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<ClaimResponse> mine(String email) {
        return claims.findByClaimantIdOrderByCreatedAtDesc(itemService.currentUser(email).getId())
                .stream().map(ClaimResponse::from).toList();
    }

    @Transactional
    public ClaimResponse decide(String email, Long claimId, boolean approve) {
        Claim c = claims.findById(claimId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Claim not found"));
        Item item = c.getItem();
        itemService.requireOwnerOrAdmin(email, item);
        if (c.getStatus() != ClaimStatus.PENDING)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Claim already decided");
        if (approve) {
            if (item.getStatus() == ItemStatus.RETURNED)
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Item is already returned");
            c.setStatus(ClaimStatus.APPROVED);
            item.setStatus(ItemStatus.RETURNED);
            // reject every other pending claim for the same item
            claims.findByItemIdOrderByCreatedAtDesc(item.getId()).stream()
                    .filter(o -> !o.getId().equals(c.getId()) && o.getStatus() == ClaimStatus.PENDING)
                    .forEach(o -> o.setStatus(ClaimStatus.REJECTED));
        } else {
            c.setStatus(ClaimStatus.REJECTED);
        }
        return ClaimResponse.from(c);
    }
}
