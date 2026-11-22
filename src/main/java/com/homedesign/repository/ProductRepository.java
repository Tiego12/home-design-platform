package com.homedesign.repository;
import com.homedesign.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ProductRepository extends JpaRepository<Product,Long> { java.util.List<Product> findByCategoryIgnoreCase(String category); }
