package com.catcare.repository;

import com.catcare.entity.AdoptionApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface AdoptionRepository extends JpaRepository<AdoptionApplication, Long> {

    List<AdoptionApplication> findByCatIdOrderByCreatedAtDesc(Long catId);

    boolean existsByCatIdAndUserId(Long catId, Long userId);

    @Query("SELECT a FROM AdoptionApplication a LEFT JOIN FETCH a.cat WHERE a.user.id = :userId ORDER BY a.createdAt DESC")
    List<AdoptionApplication> findByUserIdOrderByCreatedAtDesc(Long userId);

    @Query("SELECT a FROM AdoptionApplication a LEFT JOIN FETCH a.cat LEFT JOIN FETCH a.user ORDER BY a.createdAt DESC")
    List<AdoptionApplication> findAllOrderByCreatedAtDesc();

    void deleteByCatId(Long catId);

    long countByStatus(String status);
}
