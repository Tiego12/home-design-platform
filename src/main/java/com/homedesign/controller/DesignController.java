package com.homedesign.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.homedesign.model.Design;
import com.homedesign.repository.DesignRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/designs")
public class DesignController {
    private final DesignRepository designs;
    private final ObjectMapper mapper;

    public DesignController(DesignRepository designs, ObjectMapper mapper) {
        this.designs = designs;
        this.mapper = mapper;
    }

    private String requireCustomer(HttpSession session) {
        String email = (String) session.getAttribute("customerEmail");
        if (email == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please sign in first.");
        return email;
    }

    private Design ownedDesign(Long id, String email) {
        Design design = designs.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Design not found."));
        if (!email.equals(design.getCustomerEmail()))
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Design not found.");
        return design;
    }

    @PostMapping
    public Map<String, Object> create(@RequestBody JsonNode body, HttpSession session) {
        String email = requireCustomer(session);
        String title = body.path("title").asText("My room design").trim();
        String room = body.path("roomType").asText("Living Room").trim();
        if (title.isBlank()) title = "My room design";
        try {
            Design saved = designs.save(new Design(email, title, room, mapper.writeValueAsString(body)));
            return Map.of("ok", true, "id", saved.getId(), "message", "Design saved successfully.");
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The design could not be saved.");
        }
    }

    @PutMapping("/{id}")
    public Map<String, Object> update(@PathVariable Long id, @RequestBody JsonNode body, HttpSession session) {
        String email = requireCustomer(session);
        Design existing = ownedDesign(id, email);
        String title = body.path("title").asText("My room design").trim();
        existing.setTitle(title.isBlank() ? "My room design" : title);
        existing.setRoomType(body.path("roomType").asText("Living Room").trim());
        try {
            existing.setDesignJson(mapper.writeValueAsString(body));
            designs.save(existing);
            return Map.of("ok", true, "id", existing.getId(), "message", "Design updated successfully.");
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The design could not be updated.");
        }
    }

    @GetMapping("/{id}")
    public Design get(@PathVariable Long id, HttpSession session) {
        return ownedDesign(id, requireCustomer(session));
    }

    @GetMapping
    public List<Design> mine(HttpSession session) {
        return designs.findByCustomerEmailOrderByCreatedAtDesc(requireCustomer(session));
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> delete(@PathVariable Long id, HttpSession session) {
        Design design = ownedDesign(id, requireCustomer(session));
        designs.delete(design);
        return Map.of("ok", true, "message", "Design deleted.");
    }
}
