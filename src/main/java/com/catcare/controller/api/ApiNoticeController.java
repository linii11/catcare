package com.catcare.controller.api;

import com.catcare.common.ApiResponse;
import com.catcare.dto.api.ApiDtoMapper;
import com.catcare.dto.api.NoticeApiDto;
import com.catcare.service.NoticeService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/notices")
public class ApiNoticeController {

    private final NoticeService noticeService;

    public ApiNoticeController(NoticeService noticeService) {
        this.noticeService = noticeService;
    }

    @GetMapping
    public ApiResponse<List<NoticeApiDto>> list() {
        List<NoticeApiDto> list = noticeService.getAllNotices().stream()
                .map(ApiDtoMapper::toNoticeDto)
                .collect(Collectors.toList());
        return ApiResponse.success(list);
    }
}

