package com.catcare.controller.api;

import com.catcare.common.ApiResponse;
import com.catcare.dto.api.ApiDtoMapper;
import com.catcare.dto.api.CatApiDto;
import com.catcare.service.CatService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/cats")
public class ApiCatController {

    private final CatService catService;

    public ApiCatController(CatService catService) {
        this.catService = catService;
    }

    @GetMapping
    public ApiResponse<List<CatApiDto>> list() {
        List<CatApiDto> list = catService.findAll().stream().map(ApiDtoMapper::toCatDto).collect(Collectors.toList());
        return ApiResponse.success(list);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CatApiDto>> detail(@PathVariable Long id) {
        return catService.findById(id)
                .map(cat -> ResponseEntity.ok(ApiResponse.success(ApiDtoMapper.toCatDto(cat))))
                .orElseGet(() -> ResponseEntity.status(404).body(ApiResponse.error(4040, "猫咪不存在")));
    }
}

