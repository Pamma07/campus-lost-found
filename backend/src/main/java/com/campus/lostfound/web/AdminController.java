package com.campus.lostfound.web;

import com.campus.lostfound.dto.Dtos.Stats;
import com.campus.lostfound.model.ItemStatus;
import com.campus.lostfound.model.ItemType;
import com.campus.lostfound.repo.ItemRepository;
import com.campus.lostfound.repo.UserRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class AdminController {
    private final ItemRepository items;
    private final UserRepository users;

    public AdminController(ItemRepository items, UserRepository users) {
        this.items = items; this.users = users;
    }

    /** Public summary numbers shown on the home page. */
    @GetMapping("/api/stats")
    public Stats stats() {
        List<com.campus.lostfound.model.Item> all = items.findAll();
        long lost = all.stream().filter(i -> i.getType() == ItemType.LOST).count();
        long returned = all.stream().filter(i -> i.getStatus() == ItemStatus.RETURNED).count();
        return new Stats(all.size(), lost, all.size() - lost, returned, users.count());
    }
}
