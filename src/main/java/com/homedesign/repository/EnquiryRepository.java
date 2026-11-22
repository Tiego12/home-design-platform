package com.homedesign.repository;
import com.homedesign.model.Enquiry;
import org.springframework.data.jpa.repository.JpaRepository;
public interface EnquiryRepository extends JpaRepository<Enquiry,Long> { java.util.List<Enquiry> findAllByOrderByCreatedAtDesc(); }
