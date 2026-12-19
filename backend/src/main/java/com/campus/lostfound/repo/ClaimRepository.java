package com.campus.lostfound.repo;

import com.campus.lostfound.model.Claim;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ClaimRepository extends JpaRepository<Claim, Long> {
    List<Claim> findByItemIdOrderByCreatedAtDesc(Long itemId);
    List<Claim> findByClaimantIdOrderByCreatedAtDesc(Long claimantId);
    boolean existsByItemIdAndClaimantId(Long itemId, Long claimantId);
    void deleteByItemId(Long itemId);
}
