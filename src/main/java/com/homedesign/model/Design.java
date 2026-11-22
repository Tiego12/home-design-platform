package com.homedesign.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "designs")
public class Design {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String customerEmail;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String roomType;

    @Column(columnDefinition = "TEXT")
    private String designJson;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Design() {
    }

    public Design(String customerEmail, String title, String roomType, String designJson) {
        this.customerEmail = customerEmail;
        this.title = title;
        this.roomType = roomType;
        this.designJson = designJson;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getRoomType() {
        return roomType;
    }

    public void setRoomType(String roomType) {
        this.roomType = roomType;
    }

    public String getDesignJson() {
        return designJson;
    }

    public void setDesignJson(String designJson) {
        this.designJson = designJson;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
