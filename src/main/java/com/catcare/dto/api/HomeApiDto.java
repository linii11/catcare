package com.catcare.dto.api;

import java.util.List;

public class HomeApiDto {
    private List<CatApiDto> hotCats;
    private List<NoticeApiDto> latestNotices;
    private List<HotPostHomeItemDto> hotPosts;

    public List<CatApiDto> getHotCats() { return hotCats; }
    public void setHotCats(List<CatApiDto> hotCats) { this.hotCats = hotCats; }
    public List<NoticeApiDto> getLatestNotices() { return latestNotices; }
    public void setLatestNotices(List<NoticeApiDto> latestNotices) { this.latestNotices = latestNotices; }
    public List<HotPostHomeItemDto> getHotPosts() { return hotPosts; }
    public void setHotPosts(List<HotPostHomeItemDto> hotPosts) { this.hotPosts = hotPosts; }
}

