package com.homedesign.model;
import jakarta.persistence.*;
@Entity
@Table(name="customers")
public class Customer {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(unique=true,nullable=false) private String email;
 private String fullName;
 @Column(nullable=false) private String passwordHash;
 public Customer() {}
 public Customer(String n,String e,String p){fullName=n;email=e;passwordHash=p;}
 public Long getId(){return id;} public String getEmail(){return email;} public String getFullName(){return fullName;} public String getPasswordHash(){return passwordHash;}
}
