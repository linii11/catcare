package com.catcare.service;

import com.catcare.entity.Notice;
import com.catcare.repository.NoticeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class NoticeService {

    public static final String TYPE_ANNOUNCE = "公告";
    public static final String TYPE_SCIENCE = "科普";

    /** 演示/固定文案：不置顶，且在同类型内排在最后 */
    private static final Set<String> SORT_LAST_UNPINNED_TITLES = Set.of(
            "关于规范校园流浪猫喂养的通知",
            "期末考试期间云养护安排"
    );

    private final NoticeRepository noticeRepository;

    public NoticeService(NoticeRepository noticeRepository) {
        this.noticeRepository = noticeRepository;
    }

    private static boolean isSortLastTitle(Notice n) {
        String t = n.getTitle();
        return t != null && SORT_LAST_UNPINNED_TITLES.contains(t.trim());
    }

    private static Comparator<Notice> noticeOrder() {
        // 注意：不能把 .reversed() 写在整条链最后，否则会连「置顶优先」一起反转，导致未置顶排在置顶上面
        Comparator<Notice> byCreatedDesc = Comparator.comparing(
                Notice::getCreatedAt,
                Comparator.nullsLast(Comparator.naturalOrder()))
                .reversed();
        return Comparator.comparing(Notice::isPinned).reversed()
                .thenComparing(NoticeService::isSortLastTitle)
                .thenComparing(byCreatedDesc);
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

    /** 指定标题的公告取消置顶并落库（与列表排序「置底」一致） */
    private void unpinSortLastTitles() {
        List<Notice> changed = new ArrayList<>();
        for (Notice n : noticeRepository.findAll()) {
            if (isSortLastTitle(n) && n.isPinned()) {
                n.setPinned(false);
                changed.add(n);
            }
        }
        if (!changed.isEmpty()) {
            noticeRepository.saveAll(changed);
        }
    }

    /** 历史数据 created_at 为空时，前端会显示异常；仅对置底文案补默认时间 */
    private void backfillCreatedAtForSortLastTitles() {
        List<Notice> changed = new ArrayList<>();
        LocalDateTime fallback = LocalDateTime.of(2020, 1, 1, 0, 0);
        for (Notice n : noticeRepository.findAll()) {
            if (isSortLastTitle(n) && n.getCreatedAt() == null) {
                n.setCreatedAt(fallback);
                changed.add(n);
            }
        }
        if (!changed.isEmpty()) {
            noticeRepository.saveAll(changed);
        }
    }

    @Transactional
    public List<Notice> getAllNoticesOrdered() {
        unpinNoticesWithMissingCreatedAt();
        unpinSortLastTitles();
        backfillCreatedAtForSortLastTitles();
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

    public Optional<String> deleteById(Long id) {
        if (!noticeRepository.existsById(id)) {
            return Optional.of("公告不存在");
        }
        noticeRepository.deleteById(id);
        return Optional.empty();
    }

}
