package com.homedesign.repository;

import com.homedesign.model.Design;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DesignRepository extends JpaRepository<Design, Long> {

    List<Design> findByCustomerEmailOrderByCreatedAtDesc(String customerEmail);
}
