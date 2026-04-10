package com.catcare.service;

import com.catcare.entity.Notice;
import com.catcare.repository.NoticeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class NoticeService {

    public static final String TYPE_ANNOUNCE = "公告";
    public static final String TYPE_SCIENCE = "科普";

    private final NoticeRepository noticeRepository;

    public NoticeService(NoticeRepository noticeRepository) {
        this.noticeRepository = noticeRepository;
    }

    private static Comparator<Notice> noticeOrder() {
        return Comparator.comparing(Notice::isPinned).reversed()
                .thenComparing(Notice::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder())).reversed();
    }

    /** 无发布时间的置顶公告自动取消置顶并落库 */
    private void unpinNoticesWithMissingCreatedAt() {
        List<Notice> broken = noticeRepository.findByPinnedIsTrueAndCreatedAtIsNull();
        if (broken.isEmpty()) return;
        for (Notice n : broken) {
            n.setPinned(false);
        }
        noticeRepository.saveAll(broken);
    }

    @Transactional
    public List<Notice> getAllNoticesOrdered() {
        unpinNoticesWithMissingCreatedAt();
        return noticeRepository.findAll().stream()
                .sorted(noticeOrder())
                .collect(Collectors.toList());
    }

    public List<Notice> getLatestNotices(int limit) {
        List<Notice> list = getAllNoticesOrdered();
        if (list.size() <= limit) {
            return list;
        }
        return list.subList(0, limit);
    }

    public List<Notice> getAllNotices() {
        return getAllNoticesOrdered();
    }

    public Notice create(String title, String content) {
        return create(title, content, TYPE_ANNOUNCE, false);
    }

    public Notice create(String title, String content, String noticeType, boolean pinned) {
        Notice n = new Notice();
        n.setTitle(title.trim());
        n.setContent(content.trim());
        n.setCreatedAt(LocalDateTime.now());
        n.setNoticeType(normalizeNoticeType(noticeType));
        n.setPinned(pinned);
        return noticeRepository.save(n);
    }

    public String normalizeNoticeType(String type) {
        if (type == null) return TYPE_ANNOUNCE;
        String t = type.trim();
        if (TYPE_SCIENCE.equals(t)) return TYPE_SCIENCE;
        return TYPE_ANNOUNCE;
    }

    public Optional<String> setPinned(Long id, boolean pinned) {
        Optional<Notice> opt = noticeRepository.findById(id);
        if (opt.isEmpty()) return Optional.of("公告不存在");
        Notice n = opt.get();
        n.setPinned(pinned);
        noticeRepository.save(n);
        return Optional.empty();
    }

}
