package com.catcare.dto.api;

import com.catcare.entity.Cat;
import com.catcare.entity.Notice;

public final class ApiDtoMapper {
    private ApiDtoMapper() {}

    public static CatApiDto toCatDto(Cat c) {
        CatApiDto d = new CatApiDto();
        d.setId(c.getId());
        d.setName(c.getName());
        d.setGender(c.getGender());
        d.setAge(c.getAge());
        d.setCoatColor(c.getCoatColor());
        d.setPersonality(c.getPersonality());
        d.setLocation(c.getLocation());
        d.setHealthStatus(c.getHealthStatus());
        d.setVaccination(c.getVaccination());
        d.setNeutered(c.getNeutered());
        d.setAdoptionStatus(c.getAdoptionStatus());
        d.setAdopterInfo(c.getAdopterInfo());
        d.setAdoptionNote(c.getAdoptionNote());
        d.setStatus(c.getStatus());
        d.setHot(c.getHot());
        d.setCoverImageUrl(c.getCoverImageUrl());
        d.setAdoptionTime(c.getAdoptionTime());
        return d;
    }

    public static NoticeApiDto toNoticeDto(Notice n) {
        NoticeApiDto d = new NoticeApiDto();
        d.setId(n.getId());
        d.setTitle(n.getTitle());
        d.setContent(n.getContent());
        d.setCreatedAt(n.getCreatedAt());
        d.setNoticeType(n.getNoticeType());
        d.setPinned(n.isPinned());
        return d;
    }
}

