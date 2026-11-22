package com.homedesign.controller;

import com.homedesign.model.*;
import com.homedesign.repository.*;
import com.homedesign.config.CsrfProtectionConfig;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Locale;
import java.util.Optional;

@Controller
public class WebController {
    private final ProductRepository products;
    private final DesignRepository designs;
    private final EnquiryRepository enquiries;
    private final CustomerRepository customers;

    public WebController(ProductRepository products, DesignRepository designs,
                         EnquiryRepository enquiries, CustomerRepository customers) {
        this.products = products;
        this.designs = designs;
        this.enquiries = enquiries;
        this.customers = customers;
    }

    @ModelAttribute("signedInName")
    public String signedInName(HttpSession session) {
        Object name = session.getAttribute("customerName");
        return name == null ? "" : name.toString();
    }

    @ModelAttribute("isAdmin")
    public boolean isAdmin(HttpSession session) {
        return Boolean.TRUE.equals(session.getAttribute("isAdmin"));
    }

    @ModelAttribute("csrfToken")
    public String csrfToken(HttpSession session) {
        return CsrfProtectionConfig.getOrCreateToken(session);
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("featured", products.findAll().stream().limit(3).toList());
        return "index";
    }

    @GetMapping("/products")
    public String productList(@RequestParam(required = false) String category, Model model) {
        model.addAttribute("products", category == null || category.isBlank()
                ? products.findAll() : products.findByCategoryIgnoreCase(category.trim()));
        model.addAttribute("category", category == null ? "" : category);
        return "products";
    }

    @GetMapping("/designer")
    public String designer(@RequestParam(required = false) Long designId, Model model) {
        model.addAttribute("designId", designId == null ? "" : designId);
        model.addAttribute("catalogueProducts", products.findAll());
        return "designer";
    }

    @GetMapping("/register")
    public String register() { return "register"; }

    @PostMapping("/register")
    public String registerPost(@RequestParam String fullName, @RequestParam String email,
                               @RequestParam String password, HttpServletRequest request, Model model) {
        String cleanName = fullName.trim();
        String cleanEmail = email.trim().toLowerCase(Locale.ROOT);
        if (cleanName.isBlank() || cleanEmail.isBlank() || password.length() < 8) {
            model.addAttribute("error", "Enter your name and email, and use a password of at least 8 characters.");
            return "register";
        }
        if (customers.existsByEmail(cleanEmail)) {
            model.addAttribute("error", "An account with that email already exists.");
            return "register";
        }
        Customer customer = customers.save(new Customer(cleanName, cleanEmail,
                new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder().encode(password)));
        HttpSession old = request.getSession(false);
        if (old != null) old.invalidate();
        HttpSession session = request.getSession(true);
        session.setAttribute("customerEmail", customer.getEmail());
        session.setAttribute("customerName", customer.getFullName());
        return "redirect:/dashboard";
    }

    @GetMapping("/login")
    public String login() { return "login"; }

    @PostMapping("/login")
    public String loginPost(@RequestParam String email, @RequestParam String password,
                            HttpServletRequest request, Model model) {
        String cleanEmail = email.trim().toLowerCase(Locale.ROOT);
        Optional<Customer> customer = customers.findByEmail(cleanEmail);
        if (customer.isEmpty() || !new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder()
                .matches(password, customer.get().getPasswordHash())) {
            model.addAttribute("error", "Email or password is incorrect.");
            return "login";
        }
        HttpSession old = request.getSession(false);
        if (old != null) old.invalidate();
        HttpSession session = request.getSession(true);
        session.setAttribute("customerEmail", customer.get().getEmail());
        session.setAttribute("customerName", customer.get().getFullName());
        return "redirect:/dashboard";
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        String email = (String) session.getAttribute("customerEmail");
        if (email == null) return "redirect:/login";
        model.addAttribute("designs", designs.findByCustomerEmailOrderByCreatedAtDesc(email));
        return "dashboard";
    }

    @GetMapping("/admin/login")
    public String adminLogin() { return "admin-login"; }

    @PostMapping("/admin/login")
    public String adminLoginPost(@RequestParam String email, @RequestParam String password,
                                 HttpServletRequest request, Model model) {
        String configuredEmail = System.getenv().getOrDefault("ADMIN_EMAIL", "");
        String configuredPassword = System.getenv().getOrDefault("ADMIN_PASSWORD", "");
        if (configuredPassword.isBlank() || !configuredEmail.equalsIgnoreCase(email.trim()) || !configuredPassword.equals(password)) {
            model.addAttribute("error", "Admin email or password is incorrect.");
            return "admin-login";
        }
        HttpSession old = request.getSession(false);
        if (old != null) old.invalidate();
        request.getSession(true).setAttribute("isAdmin", true);
        return "redirect:/admin";
    }

    @PostMapping("/admin/logout")
    public String adminLogout(HttpSession session) {
        session.removeAttribute("isAdmin");
        return "redirect:/";
    }

    @GetMapping("/admin")
    public String admin(HttpSession session, Model model) {
        if (!Boolean.TRUE.equals(session.getAttribute("isAdmin"))) return "redirect:/admin/login";
        model.addAttribute("products", products.findAll());
        model.addAttribute("enquiries", enquiries.findAllByOrderByCreatedAtDesc());
        model.addAttribute("designs", designs.findAll());
        model.addAttribute("customers", customers.findAll());
        return "admin";
    }

    @GetMapping("/contact")
    public String contact() { return "contact"; }

    @PostMapping("/contact")
    public String contactPost(@RequestParam String customerName, @RequestParam String email,
                              @RequestParam(required = false) String phone, @RequestParam String message,
                              Model model) {
        if (customerName.isBlank() || email.isBlank() || message.isBlank()) {
            model.addAttribute("error", "Please complete your name, email and message.");
            return "contact";
        }
        enquiries.save(new Enquiry(customerName.trim(), email.trim().toLowerCase(Locale.ROOT),
                phone == null ? "" : phone.trim(), message.trim()));
        model.addAttribute("success", "Thank you. Your enquiry has been submitted.");
        return "contact";
    }
}
