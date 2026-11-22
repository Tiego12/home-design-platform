package com.homedesign.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
@Entity
public class Product {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 private String name; private String category; private String description;
 private BigDecimal price; private String imageUrl;
 public Product() {}
 public Product(String name,String category,String description,BigDecimal price,String imageUrl){this.name=name;this.category=category;this.description=description;this.price=price;this.imageUrl=imageUrl;}
 public Long getId(){return id;} public String getName(){return name;} public String getCategory(){return category;}
 public String getDescription(){return description;} public BigDecimal getPrice(){return price;} public String getImageUrl(){return imageUrl;}
 public void setName(String v){name=v;} public void setCategory(String v){category=v;} public void setDescription(String v){description=v;}
 public void setPrice(BigDecimal v){price=v;} public void setImageUrl(String v){imageUrl=v;}
}
