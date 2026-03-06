package com.catcare.dto;

import com.catcare.entity.Cat;
import java.util.List;

public class CategoryGroup {

    private final String name;
    private final String displayName;
    private final List<Cat> cats;

    public CategoryGroup(String name, String displayName, List<Cat> cats) {
        this.name = name;
        this.displayName = displayName != null ? displayName : name;
        this.cats = cats;
    }

    public String getName() { return name; }
    public String getDisplayName() { return displayName; }
    public List<Cat> getCats() { return cats; }
}
