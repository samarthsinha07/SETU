package com.campus.hub.repository;

import com.campus.hub.entity.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CompanyRepository extends JpaRepository<Company, Long> {
    Optional<Company> findByName(String name);
    List<Company> findByIsVerified(Boolean isVerified);
    Long countByIsVerifiedFalse();
}
