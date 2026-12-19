package com.campus.lostfound.dto;

import com.campus.lostfound.model.*;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.time.LocalDate;

public final class Dtos {
    private Dtos() {}

    public record RegisterRequest(
            @NotBlank String name,
            @Email @NotBlank String email,
            @NotBlank @Size(min = 6, message = "must be at least 6 characters") String password) {}

    public record LoginRequest(@Email @NotBlank String email, @NotBlank String password) {}

    public record AuthResponse(String token, Long userId, String name, String email, Role role) {}

    public record ItemRequest(
            @NotBlank String title,
            @Size(max = 2000) String description,
            String category,
            String location,
            LocalDate eventDate,
            @NotNull ItemType type,
            String imageUrl) {}

    public record ItemResponse(Long id, String title, String description, String category, String location,
                               LocalDate eventDate, ItemType type, ItemStatus status, String imageUrl,
                               Long reporterId, String reporterName, Instant createdAt) {
        public static ItemResponse from(Item i) {
            return new ItemResponse(i.getId(), i.getTitle(), i.getDescription(), i.getCategory(), i.getLocation(),
                    i.getEventDate(), i.getType(), i.getStatus(), i.getImageUrl(),
                    i.getReporter().getId(), i.getReporter().getName(), i.getCreatedAt());
        }
    }

    public record ClaimRequest(@NotBlank @Size(max = 1000) String message) {}

    /** Claimant email is only filled in once the claim is approved. */
    public record ClaimResponse(Long id, Long itemId, String itemTitle, Long claimantId, String claimantName,
                                String claimantEmail, String message, ClaimStatus status, Instant createdAt) {
        public static ClaimResponse from(Claim c) {
            String email = c.getStatus() == ClaimStatus.APPROVED ? c.getClaimant().getEmail() : null;
            return new ClaimResponse(c.getId(), c.getItem().getId(), c.getItem().getTitle(),
                    c.getClaimant().getId(), c.getClaimant().getName(), email,
                    c.getMessage(), c.getStatus(), c.getCreatedAt());
        }
    }

    public record Stats(long totalItems, long lost, long found, long returned, long users) {}
}
