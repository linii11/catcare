package com.catcare.controller.api;

import com.catcare.common.ApiResponse;
import com.catcare.dto.PostWithStats;
import com.catcare.dto.api.ApiDtoMapper;
import com.catcare.dto.api.HomeApiDto;
import com.catcare.dto.api.HotPostHomeItemDto;
import com.catcare.entity.User;
import com.catcare.service.HomeService;
import com.catcare.service.NoticeService;
import com.catcare.service.PostService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class ApiHomeController {

    private final HomeService homeService;
    private final NoticeService noticeService;
    private final PostService postService;

    public ApiHomeController(HomeService homeService, NoticeService noticeService, PostService postService) {
        this.homeService = homeService;
        this.noticeService = noticeService;
        this.postService = postService;
    }

    @GetMapping("/home")
    public ApiResponse<HomeApiDto> home(@ModelAttribute("currentUser") User currentUser) {
        Long userId = currentUser != null ? currentUser.getId() : null;
        HomeApiDto data = new HomeApiDto();
        data.setHotCats(homeService.getHotCats().stream().map(ApiDtoMapper::toCatDto).collect(Collectors.toList()));
        data.setLatestNotices(noticeService.getLatestNotices(5).stream().map(ApiDtoMapper::toNoticeDto).collect(Collectors.toList()));
        data.setHotPosts(postService.findHotPostsForHome(5, userId).stream()
                .map(ApiHomeController::toHotPostItem)
                .collect(Collectors.toList()));
        return ApiResponse.success(data);
    }

    private static HotPostHomeItemDto toHotPostItem(PostWithStats s) {
        HotPostHomeItemDto d = new HotPostHomeItemDto();
        d.setId(s.getPost().getId());
        d.setContent(s.getPost().getContent());
        d.setCreatedAt(s.getPost().getCreatedAt());
        d.setUsername(s.getPost().getUser() != null ? s.getPost().getUser().getUsername() : "-");
        d.setLikeCount(s.getLikeCount());
        d.setCommentCount(s.getCommentCount());
        return d;
    }
}

