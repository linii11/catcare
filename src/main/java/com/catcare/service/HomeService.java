package com.catcare.service;

import com.catcare.entity.Cat;
import com.catcare.repository.CatRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HomeService {

    private final CatRepository catRepository;

    public HomeService(CatRepository catRepository) {
        this.catRepository = catRepository;
    }

    public List<Cat> getHotCats() {
        return catRepository.findTop6ByHotTrueOrderByIdDesc();
    }
}
