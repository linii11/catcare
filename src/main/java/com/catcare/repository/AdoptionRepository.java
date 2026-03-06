package com.catcare.repository;

import com.catcare.entity.AdoptionApplication;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AdoptionRepository extends JpaRepository<AdoptionApplication, Long> {

    List<AdoptionApplication> findByCatIdOrderByCreatedAtDesc(Long catId);

    boolean existsByCatIdAndUserId(Long catId, Long userId);

    List<AdoptionApplication> findByUserIdOrderByCreatedAtDesc(Long userId);
}
