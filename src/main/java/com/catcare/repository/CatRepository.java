package com.catcare.repository;

import com.catcare.entity.Cat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface CatRepository extends JpaRepository<Cat, Long> {

    List<Cat> findTop6ByHotTrueOrderByIdDesc();

    List<Cat> findAllByOrderByIdDesc();

    List<Cat> findAllByOrderByIdAsc();

    @Query("SELECT DISTINCT c.location FROM Cat c WHERE c.location IS NOT NULL AND c.location != '' ORDER BY c.location")
    List<String> findDistinctLocations();

    List<Cat> findByAdoptionStatusOrderByIdDesc(String adoptionStatus);
}
