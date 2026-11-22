package com.homedesign.controller;

import com.homedesign.model.Enquiry;
import com.homedesign.model.Product;
import com.homedesign.repository.EnquiryRepository;
import com.homedesign.repository.ProductRepository;
import com.homedesign.service.ProductImageStorageService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Set;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private final ProductRepository products;
    private final EnquiryRepository enquiries;
    private final ProductImageStorageService imageStorage;

    public AdminController(ProductRepository products, EnquiryRepository enquiries, ProductImageStorageService imageStorage) {
        this.products = products; this.enquiries = enquiries; this.imageStorage = imageStorage;
    }

    private void requireAdmin(HttpSession session) {
        if (!Boolean.TRUE.equals(session.getAttribute("isAdmin")))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Administrator access required.");
    }
    private void validateProduct(String name, String category, BigDecimal price) {
        if (name == null || name.isBlank() || name.length() > 120 || category == null || category.isBlank() || category.length() > 80 || price == null || price.signum() < 0)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Enter a valid name, category and non-negative price.");
    }

    @PostMapping(value = "/products", consumes = {"multipart/form-data", "application/x-www-form-urlencoded"})
    public String add(@RequestParam String name, @RequestParam String category,
                      @RequestParam(required = false) String description, @RequestParam BigDecimal price,
                      @RequestParam(required = false) String imageUrl, @RequestParam(required = false) MultipartFile image,
                      HttpSession session) {
        requireAdmin(session); validateProduct(name, category, price);
        String storedImage = imageStorage.store(image);
        String finalImage = storedImage != null ? storedImage : safeImageUrl(imageUrl);
        products.save(new Product(name.trim(), category.trim(), description == null ? "" : description.trim(), price, finalImage));
        return "redirect:/admin";
    }

    @PostMapping(value = "/products/{id}/update", consumes = {"multipart/form-data", "application/x-www-form-urlencoded"})
    public String update(@PathVariable Long id, @RequestParam String name, @RequestParam String category,
                         @RequestParam(required = false) String description, @RequestParam BigDecimal price,
                         @RequestParam(required = false) String imageUrl, @RequestParam(required = false) MultipartFile image,
                         HttpSession session) {
        requireAdmin(session); validateProduct(name, category, price);
        Product product = products.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found."));
        String uploaded = imageStorage.store(image);
        String newImage = uploaded != null ? uploaded : safeImageUrl(imageUrl);
        if (uploaded != null || (imageUrl != null && !imageUrl.isBlank())) {
            imageStorage.deleteIfLocal(product.getImageUrl()); product.setImageUrl(newImage);
        }
        product.setName(name.trim()); product.setCategory(category.trim());
        product.setDescription(description == null ? "" : description.trim()); product.setPrice(price);
        products.save(product);
        return "redirect:/admin";
    }

    private String safeImageUrl(String value) {
        if (value == null || value.isBlank()) return "";
        String trimmed = value.trim();
        if (!(trimmed.startsWith("https://") || trimmed.startsWith("http://") || trimmed.startsWith("/uploads/")))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Image URL must use http://, https:// or a stored upload.");
        return trimmed;
    }

    @PostMapping("/products/{id}/delete")
    public String delete(@PathVariable Long id, HttpSession session) {
        requireAdmin(session);
        Product product = products.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found."));
        imageStorage.deleteIfLocal(product.getImageUrl()); products.delete(product);
        return "redirect:/admin";
    }

    @PostMapping("/enquiries/{id}/status")
    public String updateEnquiry(@PathVariable Long id, @RequestParam String status, HttpSession session) {
        requireAdmin(session);
        Enquiry enquiry = enquiries.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Enquiry not found."));
        if (!Set.of("NEW", "IN_PROGRESS", "QUOTED", "CLOSED").contains(status))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid enquiry status.");
        enquiry.setStatus(status); enquiries.save(enquiry);
        return "redirect:/admin";
    }
}
