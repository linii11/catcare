package com.catcare.service;

import com.catcare.dto.CategoryGroup;
import com.catcare.entity.Cat;
import com.catcare.repository.AdoptionRepository;
import com.catcare.repository.CatRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class CatService {

    private static final String[] CATEGORY_ORDER = {"三花玳瑁", "橘猫橘白", "纯色", "奶牛", "狸花"};
    private static final Map<String, String> CATEGORY_DISPLAY_NAMES = Map.of(
            "三花玳瑁", "三花与玳瑁", "橘猫橘白", "橘猫与橘白", "纯色", "纯色猫", "奶牛", "奶牛猫", "狸花", "狸花猫");
    private static final Map<String, String> COAT_TO_CATEGORY = Map.ofEntries(
            Map.entry("三花", "三花玳瑁"), Map.entry("玳瑁", "三花玳瑁"),
            Map.entry("橘色", "橘猫橘白"), Map.entry("橘白", "橘猫橘白"),
            Map.entry("纯白", "纯色"), Map.entry("纯黑", "纯色"),
            Map.entry("奶牛", "奶牛"), Map.entry("狸花", "狸花"));

    private final CatRepository catRepository;
    private final AdoptionRepository adoptionRepository;

    public CatService(CatRepository catRepository, AdoptionRepository adoptionRepository) {
        this.catRepository = catRepository;
        this.adoptionRepository = adoptionRepository;
    }

    public List<Cat> findAll() {
        return catRepository.findAllByOrderByIdDesc();
    }

    public Optional<Cat> findById(Long id) {
        return catRepository.findById(id);
    }

    public List<CategoryGroup> getGroupedByCategory() {
        List<Cat> all = catRepository.findAllByOrderByIdAsc();
        Map<String, List<Cat>> map = new LinkedHashMap<>();
        for (String category : CATEGORY_ORDER) map.put(category, new ArrayList<>());
        for (Cat cat : all) {
            String coat = cat.getCoatColor() != null ? cat.getCoatColor().trim() : "";
            String category = COAT_TO_CATEGORY.getOrDefault(coat, "");
            if (map.containsKey(category)) map.get(category).add(cat);
        }
        List<CategoryGroup> result = new ArrayList<>();
        for (String category : CATEGORY_ORDER) {
            List<Cat> cats = map.get(category);
            if (cats != null && !cats.isEmpty())
                result.add(new CategoryGroup(category, CATEGORY_DISPLAY_NAMES.getOrDefault(category, category), cats));
        }
        return result;
    }

    public List<String> getDistinctLocations() {
        return catRepository.findDistinctLocations();
    }

    @Transactional
    public Cat save(Cat cat) {
        return catRepository.save(cat);
    }

    @Transactional
    public void deleteById(Long id) {
        adoptionRepository.deleteByCatId(id);
        catRepository.deleteById(id);
    }
}
