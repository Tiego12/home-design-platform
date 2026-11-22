package com.homedesign.controller;

import com.homedesign.service.ProductImageStorageService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/uploads")
public class UploadController {
    private final ProductImageStorageService imageStorage;
    public UploadController(ProductImageStorageService imageStorage) { this.imageStorage = imageStorage; }

    @PostMapping("/room-image")
    public Map<String, String> uploadRoomImage(@RequestParam("image") MultipartFile image, HttpSession session) {
        if (session.getAttribute("customerEmail") == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please sign in before uploading a room picture.");
        }
        String imageUrl = imageStorage.store(image);
        if (imageUrl == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose an image to upload.");
        return Map.of("imageUrl", imageUrl, "message", "Room picture uploaded successfully.");
    }
}
