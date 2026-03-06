package com.catcare.controller;

import com.catcare.dto.CategoryGroup;
import com.catcare.service.CatService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/cats")
public class CatController {

    private final CatService catService;

    public CatController(CatService catService) {
        this.catService = catService;
    }

    @GetMapping
    public String list(Model model) {
        List<CategoryGroup> categories = catService.getGroupedByCategory();
        List<String> locations = catService.getDistinctLocations();
        model.addAttribute("categories", categories);
        model.addAttribute("locations", locations);
        return "cats";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        return catService.findById(id)
                .map(cat -> {
                    model.addAttribute("cat", cat);
                    return "cat-detail";
                })
                .orElse("redirect:/cats");
    }
}
