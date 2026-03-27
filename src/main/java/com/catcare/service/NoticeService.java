package com.catcare.service;

import com.catcare.entity.Notice;
import com.catcare.repository.NoticeRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NoticeService {

    private final NoticeRepository noticeRepository;

    public NoticeService(NoticeRepository noticeRepository) {
        this.noticeRepository = noticeRepository;
    }

    public List<Notice> getLatestNotices(int limit) {
        List<Notice> list = noticeRepository.findTop5ByOrderByCreatedAtDesc();
        if (list.size() <= limit) {
            return list;
        }
        return list.subList(0, limit);
    }

    public List<Notice> getAllNotices() {
        return noticeRepository.findAllByOrderByCreatedAtDesc();
    }

    public Notice create(String title, String content) {
        Notice n = new Notice();
        n.setTitle(title.trim());
        n.setContent(content.trim());
        n.setCreatedAt(LocalDateTime.now());
        return noticeRepository.save(n);
    }
}

