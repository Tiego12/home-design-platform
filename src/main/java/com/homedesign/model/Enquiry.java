package com.homedesign.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity
public class Enquiry {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 private String customerName; private String email; private String phone;
 @Lob private String message; private String status="NEW"; private LocalDateTime createdAt=LocalDateTime.now();
 public Enquiry() {}
 public Enquiry(String n,String e,String p,String m){customerName=n;email=e;phone=p;message=m;}
 public Long getId(){return id;} public String getCustomerName(){return customerName;} public String getEmail(){return email;} public String getPhone(){return phone;} public String getMessage(){return message;} public String getStatus(){return status;} public LocalDateTime getCreatedAt(){return createdAt;}
 public void setStatus(String s){status=s;}
}
