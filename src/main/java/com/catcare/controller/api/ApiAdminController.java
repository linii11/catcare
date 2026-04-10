package com.catcare.controller.api;

import com.catcare.common.ApiResponse;
import com.catcare.dto.PostWithStats;
import com.catcare.entity.AdoptionApplication;
import com.catcare.entity.AdminOperationLog;
import com.catcare.entity.Cat;
import com.catcare.entity.Notice;
import com.catcare.entity.User;
import com.catcare.repository.AdoptionRepository;
import com.catcare.repository.CatRepository;
import com.catcare.repository.NoticeRepository;
import com.catcare.repository.PostRepository;
import com.catcare.repository.UserRepository;
import com.catcare.service.AdminAuditService;
import com.catcare.service.AdoptionService;
import com.catcare.service.CatService;
import com.catcare.service.NoticeService;
import com.catcare.service.PostService;
import com.catcare.utils.FileUploadUtil;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeSet;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
public class ApiAdminController {

    private final AdoptionService adoptionService;
    private final NoticeService noticeService;
    private final CatService catService;
    private final PostService postService;
    private final FileUploadUtil fileUploadUtil;
    private final CatRepository catRepository;
    private final UserRepository userRepository;
    private final PostRepository postRepository;
    private final NoticeRepository noticeRepository;
    private final AdoptionRepository adoptionRepository;
    private final AdminAuditService adminAuditService;

    public ApiAdminController(AdoptionService adoptionService, NoticeService noticeService,
                              CatService catService, PostService postService, FileUploadUtil fileUploadUtil,
                              CatRepository catRepository, UserRepository userRepository,
                              PostRepository postRepository, NoticeRepository noticeRepository,
                              AdoptionRepository adoptionRepository, AdminAuditService adminAuditService) {
        this.adoptionService = adoptionService;
        this.noticeService = noticeService;
        this.catService = catService;
        this.postService = postService;
        this.fileUploadUtil = fileUploadUtil;
        this.catRepository = catRepository;
        this.userRepository = userRepository;
        this.postRepository = postRepository;
        this.noticeRepository = noticeRepository;
        this.adoptionRepository = adoptionRepository;
        this.adminAuditService = adminAuditService;
    }

    @GetMapping("/dashboard")
    public ApiResponse<Map<String, Object>> dashboard(@ModelAttribute("currentUser") User currentUser) {
        Optional<ApiResponse<Map<String, Object>>> deny = requireAdmin(currentUser);
        if (deny.isPresent()) return deny.get();
        Map<String, Object> data = statsData();
        data.put("systemLogs", List.of(
                "系统启动完成，后台模块状态正常",
                "统计快照：猫咪 " + data.get("catCount") + " 条，用户 " + data.get("userCount") + " 人，动态 " + data.get("postCount") + " 条",
                "审核队列：待审核领养申请 " + data.get("pendingAdoptionCount") + " 条",
                "内容中心：公告总数 " + data.get("noticeCount") + " 条"
        ));
        data.put("logTime", LocalDateTime.now());
        return ApiResponse.success(data);
    }

    @GetMapping("/stats")
    public ApiResponse<Map<String, Object>> stats(@ModelAttribute("currentUser") User currentUser) {
        Optional<ApiResponse<Map<String, Object>>> deny = requireAdmin(currentUser);
        if (deny.isPresent()) return deny.get();
        return ApiResponse.success(statsData());
    }

    @GetMapping("/cats")
    public ApiResponse<Map<String, Object>> cats(@ModelAttribute("currentUser") User currentUser,
                                                 @RequestParam(required = false) String keyword,
                                                 @RequestParam(required = false) String coatColor,
                                                 @RequestParam(required = false) String adoptionStatus,
                                                 @RequestParam(required = false) String healthStatus) {
        if (currentUser == null || !currentUser.isAdmin()) {
            return ApiResponse.error(4030, "仅管理员可访问");
        }
        List<Cat> all = catRepository.findAllByOrderByIdDesc();
        TreeSet<String> coats = new TreeSet<>();
        TreeSet<String> adStatuses = new TreeSet<>();
        TreeSet<String> healthStatuses = new TreeSet<>();
        for (Cat c : all) {
            if (c.getCoatColor() != null && !c.getCoatColor().trim().isEmpty()) {
                coats.add(c.getCoatColor().trim());
            }
            if (c.getAdoptionStatus() != null && !c.getAdoptionStatus().trim().isEmpty()) {
                adStatuses.add(c.getAdoptionStatus().trim());
            }
            if (c.getHealthStatus() != null && !c.getHealthStatus().trim().isEmpty()) {
                healthStatuses.add(c.getHealthStatus().trim());
            }
        }
        List<Cat> filtered = all.stream()
                .filter(c -> matchCatKeyword(c, keyword))
                .filter(c -> emptyParam(coatColor) || (c.getCoatColor() != null && c.getCoatColor().equals(coatColor.trim())))
                .filter(c -> emptyParam(adoptionStatus)
                        || (c.getAdoptionStatus() != null && c.getAdoptionStatus().equals(adoptionStatus.trim())))
                .filter(c -> emptyParam(healthStatus)
                        || (c.getHealthStatus() != null && c.getHealthStatus().equals(healthStatus.trim())))
                .collect(Collectors.toList());
        Map<String, Object> data = new HashMap<>();
        data.put("cats", filtered);
        data.put("coatColors", new ArrayList<>(coats));
        data.put("adoptionStatuses", new ArrayList<>(adStatuses));
        data.put("healthStatuses", new ArrayList<>(healthStatuses));
        return ApiResponse.success(data);
    }

    @GetMapping("/cats/{id}")
    public ApiResponse<Cat> catDetail(@PathVariable Long id, @ModelAttribute("currentUser") User currentUser) {
        if (currentUser == null || !currentUser.isAdmin()) return ApiResponse.error(4030, "仅管理员可访问");
        Cat cat = catRepository.findById(id).orElse(null);
        if (cat == null) return ApiResponse.error(4040, "猫咪不存在");
        return ApiResponse.success(cat);
    }

    @PostMapping(value = "/cats", consumes = {"multipart/form-data"})
    public ApiResponse<Map<String, Object>> createCat(@ModelAttribute("currentUser") User currentUser,
                                                      @RequestParam String name,
                                                      @RequestParam(required = false) String gender,
                                                      @RequestParam(required = false) String age,
                                                      @RequestParam(required = false) String coatColor,
                                                      @RequestParam(required = false) String personality,
                                                      @RequestParam(required = false) String location,
                                                      @RequestParam(required = false) String healthStatus,
                                                      @RequestParam(required = false) String vaccination,
                                                      @RequestParam(required = false) String neutered,
                                                      @RequestParam(required = false) String adoptionStatus,
                                                      @RequestParam(required = false) String adopterInfo,
                                                      @RequestParam(required = false) String adoptionTime,
                                                      @RequestParam(required = false) String adoptionNote,
                                                      @RequestParam(required = false) String status,
                                                      @RequestParam(required = false) MultipartFile coverImage) {
        Optional<ApiResponse<Map<String, Object>>> deny = requireAdmin(currentUser);
        if (deny.isPresent()) return deny.get();
        Cat cat = new Cat();
        fillCat(cat, name, gender, age, coatColor, personality, location, healthStatus, vaccination, neutered,
                adoptionStatus, adopterInfo, adoptionTime, adoptionNote, status, coverImage);
        Cat saved = catService.save(cat);
        adminAuditService.log(currentUser, "CREATE_CAT", "id=" + saved.getId() + " name=" + saved.getName());
        return ok("已新增猫咪");
    }

    @PostMapping(value = "/cats/{id}", consumes = {"multipart/form-data"})
    public ApiResponse<Map<String, Object>> updateCat(@PathVariable Long id,
                                                      @ModelAttribute("currentUser") User currentUser,
                                                      @RequestParam String name,
                                                      @RequestParam(required = false) String gender,
                                                      @RequestParam(required = false) String age,
                                                      @RequestParam(required = false) String coatColor,
                                                      @RequestParam(required = false) String personality,
                                                      @RequestParam(required = false) String location,
                                                      @RequestParam(required = false) String healthStatus,
                                                      @RequestParam(required = false) String vaccination,
                                                      @RequestParam(required = false) String neutered,
                                                      @RequestParam(required = false) String adoptionStatus,
                                                      @RequestParam(required = false) String adopterInfo,
                                                      @RequestParam(required = false) String adoptionTime,
                                                      @RequestParam(required = false) String adoptionNote,
                                                      @RequestParam(required = false) String status,
                                                      @RequestParam(required = false) MultipartFile coverImage) {
        Optional<ApiResponse<Map<String, Object>>> deny = requireAdmin(currentUser);
        if (deny.isPresent()) return deny.get();
        Cat cat = catRepository.findById(id).orElse(null);
        if (cat == null) return ApiResponse.error(4040, "猫咪不存在");
        fillCat(cat, name, gender, age, coatColor, personality, location, healthStatus, vaccination, neutered,
                adoptionStatus, adopterInfo, adoptionTime, adoptionNote, status, coverImage);
        catService.save(cat);
        adminAuditService.log(currentUser, "UPDATE_CAT", "id=" + id + " name=" + cat.getName());
        return ok("已保存修改");
    }

    @DeleteMapping("/cats/{id}")
    public ApiResponse<Map<String, Object>> deleteCat(@PathVariable Long id, @ModelAttribute("currentUser") User currentUser) {
        Optional<ApiResponse<Map<String, Object>>> deny = requireAdmin(currentUser);
        if (deny.isPresent()) return deny.get();
        if (!catRepository.existsById(id)) return ApiResponse.error(4040, "猫咪不存在");
        adminAuditService.log(currentUser, "DELETE_CAT", "id=" + id);
        catService.deleteById(id);
        return ok("已删除猫咪");
    }

    @GetMapping("/users")
    public ApiResponse<List<Map<String, Object>>> users(@ModelAttribute("currentUser") User currentUser) {
        Optional<ApiResponse<List<Map<String, Object>>>> deny = requireAdminUserList(currentUser);
        if (deny.isPresent()) return deny.get();
        List<Map<String, Object>> list = userRepository.findAll().stream().map(u -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", u.getId());
            m.put("username", u.getUsername());
            m.put("role", u.isAdmin() ? u.getRole() : "USER");
            m.put("admin", u.isAdmin());
            m.put("phone", u.getPhone());
            m.put("email", u.getEmail());
            m.put("createdAt", u.getCreatedAt());
            m.put("feedEnabled", u.getFeedEnabledRaw());
            m.put("adoptionEnabled", u.getAdoptionEnabledRaw());
            return m;
        }).collect(Collectors.toList());
        return ApiResponse.success(list);
    }

    @PostMapping("/users/{id}/permissions")
    public ApiResponse<Map<String, Object>> updateUserPermissions(@PathVariable Long id,
                                                                  @RequestBody Map<String, Object> body,
                                                                  @ModelAttribute("currentUser") User currentUser) {
        Optional<ApiResponse<Map<String, Object>>> deny = requireAdmin(currentUser);
        if (deny.isPresent()) return deny.get();
        User u = userRepository.findById(id).orElse(null);
        if (u == null) return ApiResponse.error(4046, "用户不存在");
        if (u.isAdmin()) return ApiResponse.error(4033, "不能修改管理员账号的权限开关");
        boolean feed = parseBool(body != null ? body.get("feedEnabled") : null, true);
        boolean adopt = parseBool(body != null ? body.get("adoptionEnabled") : null, true);
        u.setFeedEnabled(feed);
        u.setAdoptionEnabled(adopt);
        userRepository.save(u);
        adminAuditService.log(currentUser, "USER_PERMISSIONS",
                "userId=" + id + " username=" + u.getUsername()
                        + " feedEnabled=" + feed + " adoptionEnabled=" + adopt);
        return ok("已更新用户权限");
    }

    @GetMapping("/posts")
    public ApiResponse<Map<String, Object>> posts(@ModelAttribute("currentUser") User currentUser,
                                                  @RequestParam(required = false) String keyword) {
        if (currentUser == null || !currentUser.isAdmin()) {
            return ApiResponse.error(4030, "仅管理员可访问");
        }
        String kw = keyword != null ? keyword.trim() : "";
        List<Map<String, Object>> list = postService.findAllForList(null).stream()
                .map(this::toPostItem)
                .filter(m -> matchPostKeyword(m, kw))
                .collect(Collectors.toList());
        Map<String, Object> data = new HashMap<>();
        data.put("posts", list);
        return ApiResponse.success(data);
    }

    @DeleteMapping("/posts/{id}")
    public ApiResponse<Map<String, Object>> deletePost(@PathVariable Long id, @ModelAttribute("currentUser") User currentUser) {
        Optional<ApiResponse<Map<String, Object>>> deny = requireAdmin(currentUser);
        if (deny.isPresent()) return deny.get();
        if (!postRepository.existsById(id)) return ApiResponse.error(4044, "动态不存在");
        adminAuditService.log(currentUser, "DELETE_POST", "postId=" + id);
        postService.deletePostById(id);
        return ok("已删除该动态及评论、点赞");
    }

    @GetMapping("/adoptions")
    public ApiResponse<Map<String, Object>> adoptions(@ModelAttribute("currentUser") User currentUser,
                                                      @RequestParam(required = false) String keyword,
                                                      @RequestParam(required = false) String status) {
        if (currentUser == null || !currentUser.isAdmin()) {
            return ApiResponse.error(4030, "仅管理员可访问");
        }
        String st = status != null ? status.trim() : "";
        List<Map<String, Object>> list = adoptionService.findAllApplications().stream()
                .map(this::toAdoptionItem)
                .filter(m -> st.isEmpty() || st.equals(String.valueOf(m.get("status"))))
                .filter(m -> matchAdoptionKeyword(m, keyword))
                .collect(Collectors.toList());
        Map<String, Object> data = new HashMap<>();
        data.put("applications", list);
        data.put("statusOptions", List.of("待审核", "已通过", "已拒绝"));
        return ApiResponse.success(data);
    }

    @PostMapping("/adoptions/{id}/approve")
    public ApiResponse<Map<String, Object>> approve(@PathVariable Long id, @ModelAttribute("currentUser") User currentUser) {
        Optional<ApiResponse<Map<String, Object>>> deny = requireAdmin(currentUser);
        if (deny.isPresent()) return deny.get();
        Optional<String> err = adoptionService.approve(id);
        if (err.isPresent()) return ApiResponse.error(4004, err.get());
        adminAuditService.log(currentUser, "ADOPTION_APPROVE", "applicationId=" + id);
        return ok("已通过该领养申请");
    }

    @PostMapping("/adoptions/{id}/reject")
    public ApiResponse<Map<String, Object>> reject(@PathVariable Long id, @ModelAttribute("currentUser") User currentUser) {
        Optional<ApiResponse<Map<String, Object>>> deny = requireAdmin(currentUser);
        if (deny.isPresent()) return deny.get();
        Optional<String> err = adoptionService.reject(id);
        if (err.isPresent()) return ApiResponse.error(4005, err.get());
        adminAuditService.log(currentUser, "ADOPTION_REJECT", "applicationId=" + id);
        return ok("已拒绝该领养申请");
    }

    @GetMapping("/audit-logs")
    public ApiResponse<Map<String, Object>> auditLogs(@ModelAttribute("currentUser") User currentUser,
                                                        @RequestParam(defaultValue = "0") int page,
                                                        @RequestParam(defaultValue = "10") int size) {
        Optional<ApiResponse<Map<String, Object>>> deny = requireAdmin(currentUser);
        if (deny.isPresent()) return deny.get();
        Page<AdminOperationLog> pg = adminAuditService.page(page, size);
        Map<String, Object> data = new HashMap<>();
        data.put("content", pg.getContent().stream().map(AdminAuditService::toRow).collect(Collectors.toList()));
        data.put("totalPages", pg.getTotalPages());
        data.put("totalElements", pg.getTotalElements());
        data.put("number", pg.getNumber());
        data.put("size", pg.getSize());
        return ApiResponse.success(data);
    }

    @GetMapping("/notices")
    public ApiResponse<List<Notice>> notices(@ModelAttribute("currentUser") User currentUser) {
        Optional<ApiResponse<List<Notice>>> deny = requireAdminNoticeList(currentUser);
        if (deny.isPresent()) return deny.get();
        return ApiResponse.success(noticeService.getAllNotices());
    }

    @PostMapping("/notices")
    public ApiResponse<Map<String, Object>> createNotice(@ModelAttribute("currentUser") User currentUser,
                                                         @RequestParam String title,
                                                         @RequestParam String content,
                                                         @RequestParam(required = false, defaultValue = "公告") String noticeType,
                                                         @RequestParam(required = false, defaultValue = "false") boolean pinned) {
        Optional<ApiResponse<Map<String, Object>>> deny = requireAdmin(currentUser);
        if (deny.isPresent()) return deny.get();
        if (title == null || title.trim().isEmpty()) return ApiResponse.error(4006, "公告标题不能为空");
        if (content == null || content.trim().isEmpty()) return ApiResponse.error(4007, "公告内容不能为空");
        noticeService.create(title, content, noticeService.normalizeNoticeType(noticeType), pinned);
        adminAuditService.log(currentUser, "CREATE_NOTICE",
                "type=" + noticeType + " pinned=" + pinned + " title=" + title.trim());
        return ok("内容已发布");
    }

    @PostMapping("/notices/{id}/pinned")
    public ApiResponse<Map<String, Object>> setNoticePinned(@PathVariable Long id,
                                                            @RequestParam boolean pinned,
                                                            @ModelAttribute("currentUser") User currentUser) {
        Optional<ApiResponse<Map<String, Object>>> deny = requireAdmin(currentUser);
        if (deny.isPresent()) return deny.get();
        Optional<String> err = noticeService.setPinned(id, pinned);
        if (err.isPresent()) return ApiResponse.error(4048, err.get());
        adminAuditService.log(currentUser, "NOTICE_PIN", "noticeId=" + id + " pinned=" + pinned);
        return ok(pinned ? "已置顶" : "已取消置顶");
    }

    @DeleteMapping("/notices/{id}")
    public ApiResponse<Map<String, Object>> deleteNotice(@PathVariable Long id,
                                                           @ModelAttribute("currentUser") User currentUser) {
        Optional<ApiResponse<Map<String, Object>>> deny = requireAdmin(currentUser);
        if (deny.isPresent()) return deny.get();
        Optional<String> err = noticeService.deleteById(id);
        if (err.isPresent()) return ApiResponse.error(4048, err.get());
        adminAuditService.log(currentUser, "DELETE_NOTICE", "noticeId=" + id);
        return ok("已删除该公告");
    }

    private Map<String, Object> statsData() {
        Map<String, Object> data = new HashMap<>();
        data.put("catCount", catRepository.count());
        data.put("userCount", userRepository.count());
        data.put("postCount", postRepository.count());
        data.put("pendingAdoptionCount", adoptionRepository.countByStatus("待审核"));
        data.put("approvedAdoptionCount", adoptionRepository.countByStatus("已通过"));
        data.put("rejectedAdoptionCount", adoptionRepository.countByStatus("已拒绝"));
        data.put("noticeCount", noticeRepository.count());

        List<Cat> allCats = catRepository.findAll();
        Map<String, Long> catTypeCounter = new LinkedHashMap<>();
        for (Cat cat : allCats) {
            String type = emptyToNull(cat.getCoatColor());
            if (type == null) type = "未分类";
            catTypeCounter.put(type, catTypeCounter.getOrDefault(type, 0L) + 1);
        }
        long catTotal = allCats.size();
        List<Map<String, Object>> catTypeDistribution = new ArrayList<>();
        for (Map.Entry<String, Long> entry : catTypeCounter.entrySet()) {
            Map<String, Object> row = new HashMap<>();
            row.put("name", entry.getKey());
            row.put("count", entry.getValue());
            row.put("ratio", catTotal == 0 ? 0 : Math.round(entry.getValue() * 10000.0 / catTotal) / 100.0);
            catTypeDistribution.add(row);
        }
        data.put("catTypeDistribution", catTypeDistribution);

        long pending = (long) data.get("pendingAdoptionCount");
        long approved = (long) data.get("approvedAdoptionCount");
        long rejected = (long) data.get("rejectedAdoptionCount");
        long adoptionTotal = pending + approved + rejected;
        Map<String, Object> adoptionRatio = new LinkedHashMap<>();
        adoptionRatio.put("pending", pending);
        adoptionRatio.put("approved", approved);
        adoptionRatio.put("rejected", rejected);
        adoptionRatio.put("pendingPct", adoptionTotal == 0 ? 0 : Math.round(pending * 10000.0 / adoptionTotal) / 100.0);
        adoptionRatio.put("approvedPct", adoptionTotal == 0 ? 0 : Math.round(approved * 10000.0 / adoptionTotal) / 100.0);
        adoptionRatio.put("rejectedPct", adoptionTotal == 0 ? 0 : Math.round(rejected * 10000.0 / adoptionTotal) / 100.0);
        long reviewed = approved + rejected;
        adoptionRatio.put("passRate", reviewed == 0 ? 0 : Math.round(approved * 10000.0 / reviewed) / 100.0);
        data.put("adoptionRatio", adoptionRatio);

        List<User> users = userRepository.findAll();
        long adminCount = users.stream().filter(User::isAdmin).count();
        long normalCount = users.size() - adminCount;
        Map<String, Object> roleDistribution = new LinkedHashMap<>();
        roleDistribution.put("admin", adminCount);
        roleDistribution.put("user", normalCount);
        roleDistribution.put("adminPct", users.isEmpty() ? 0 : Math.round(adminCount * 10000.0 / users.size()) / 100.0);
        roleDistribution.put("userPct", users.isEmpty() ? 0 : Math.round(normalCount * 10000.0 / users.size()) / 100.0);
        data.put("userRoleDistribution", roleDistribution);

        Map<LocalDate, Long> growthMap = new LinkedHashMap<>();
        LocalDate today = LocalDate.now();
        for (int i = 6; i >= 0; i--) {
            growthMap.put(today.minusDays(i), 0L);
        }
        for (User user : users) {
            if (user.getCreatedAt() == null) continue;
            LocalDate day = user.getCreatedAt().toLocalDate();
            if (growthMap.containsKey(day)) growthMap.put(day, growthMap.get(day) + 1);
        }
        List<Map<String, Object>> growth7d = new ArrayList<>();
        for (Map.Entry<LocalDate, Long> entry : growthMap.entrySet()) {
            Map<String, Object> row = new HashMap<>();
            row.put("date", entry.getKey().toString());
            row.put("count", entry.getValue());
            growth7d.add(row);
        }
        data.put("userGrowth7d", growth7d);
        return data;
    }

    private void fillCat(Cat cat, String name, String gender, String age, String coatColor, String personality,
                         String location, String healthStatus, String vaccination, String neutered,
                         String adoptionStatus, String adopterInfo, String adoptionTime, String adoptionNote,
                         String status, MultipartFile coverImage) {
        cat.setName(name != null ? name.trim() : "");
        cat.setGender(emptyToNull(gender));
        cat.setAge(emptyToNull(age));
        cat.setCoatColor(emptyToNull(coatColor));
        cat.setPersonality(emptyToNull(personality));
        cat.setLocation(emptyToNull(location));
        cat.setHealthStatus(emptyToNull(healthStatus));
        cat.setVaccination(emptyToNull(vaccination));
        cat.setNeutered(emptyToNull(neutered));
        cat.setAdoptionStatus(emptyToNull(adoptionStatus));
        cat.setAdopterInfo(emptyToNull(adopterInfo));
        cat.setAdoptionTime(parseDateTime(adoptionTime));
        cat.setAdoptionNote(emptyToNull(adoptionNote));
        cat.setStatus(emptyToNull(status));
        if (coverImage != null && !coverImage.isEmpty()) {
            String url = fileUploadUtil.saveCatCoverImage(coverImage);
            if (url != null) cat.setCoverImageUrl(url);
        }
    }

    private LocalDateTime parseDateTime(String value) {
        String text = emptyToNull(value);
        if (text == null) return null;
        try {
            return LocalDateTime.parse(text);
        } catch (Exception ignored) {
            try {
                return LocalDateTime.parse(text, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            } catch (Exception ignoredAgain) {
                return null;
            }
        }
    }

    private Map<String, Object> toPostItem(PostWithStats item) {
        Map<String, Object> m = new HashMap<>();
        m.put("id", item.getPost().getId());
        m.put("content", item.getPost().getContent());
        m.put("username", item.getPost().getUser() != null ? item.getPost().getUser().getUsername() : "-");
        m.put("createdAt", item.getPost().getCreatedAt());
        m.put("likeCount", item.getLikeCount());
        m.put("commentCount", item.getCommentCount());
        return m;
    }

    private Map<String, Object> toAdoptionItem(AdoptionApplication app) {
        Map<String, Object> m = new HashMap<>();
        m.put("id", app.getId());
        m.put("catName", app.getCat() != null ? app.getCat().getName() : "-");
        m.put("applicantName", app.getApplicantName());
        m.put("phone", app.getPhone());
        m.put("address", app.getAddress());
        m.put("reason", app.getReason());
        m.put("status", app.getStatus());
        m.put("createdAt", app.getCreatedAt());
        m.put("userId", app.getUser() != null ? app.getUser().getId() : null);
        m.put("username", app.getUser() != null ? app.getUser().getUsername() : "-");
        m.put("catId", app.getCat() != null ? app.getCat().getId() : null);
        return m;
    }

    private static boolean emptyParam(String s) {
        return s == null || s.trim().isEmpty();
    }

    private static boolean matchCatKeyword(Cat c, String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) return true;
        String kw = keyword.trim();
        try {
            long id = Long.parseLong(kw);
            if (c.getId() != null && c.getId() == id) return true;
        } catch (NumberFormatException ignored) {
            // not numeric id
        }
        String lower = kw.toLowerCase();
        return contains(c.getName(), lower)
                || contains(c.getLocation(), lower)
                || contains(c.getPersonality(), lower)
                || contains(c.getCoatColor(), lower)
                || String.valueOf(c.getId()).contains(kw);
    }

    private static boolean contains(String field, String lowerKw) {
        return field != null && field.toLowerCase().contains(lowerKw);
    }

    private static boolean matchPostKeyword(Map<String, Object> m, String kw) {
        if (kw.isEmpty()) return true;
        try {
            long id = Long.parseLong(kw);
            Object pid = m.get("id");
            if (pid instanceof Number && ((Number) pid).longValue() == id) return true;
        } catch (NumberFormatException ignored) {
        }
        String lower = kw.toLowerCase();
        Object idObj = m.get("id");
        if (idObj != null && String.valueOf(idObj).contains(kw)) return true;
        String content = m.get("content") != null ? String.valueOf(m.get("content")) : "";
        String user = m.get("username") != null ? String.valueOf(m.get("username")) : "";
        return content.toLowerCase().contains(lower) || user.toLowerCase().contains(lower);
    }

    private static boolean matchAdoptionKeyword(Map<String, Object> m, String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) return true;
        String kw = keyword.trim();
        try {
            long id = Long.parseLong(kw);
            Object aid = m.get("id");
            Object cid = m.get("catId");
            if (aid instanceof Number && ((Number) aid).longValue() == id) return true;
            if (cid instanceof Number && ((Number) cid).longValue() == id) return true;
            Object uid = m.get("userId");
            if (uid instanceof Number && ((Number) uid).longValue() == id) return true;
        } catch (NumberFormatException ignored) {
        }
        String lower = kw.toLowerCase();
        return String.valueOf(m.get("id")).contains(kw)
                || contains(String.valueOf(m.get("catName")), lower)
                || contains(String.valueOf(m.get("username")), lower)
                || contains(String.valueOf(m.get("applicantName")), lower)
                || contains(String.valueOf(m.get("phone")), lower)
                || contains(String.valueOf(m.get("address")), lower)
                || contains(String.valueOf(m.get("reason")), lower);
    }

    private static boolean parseBool(Object v, boolean defaultVal) {
        if (v == null) return defaultVal;
        if (v instanceof Boolean b) return b;
        return Boolean.parseBoolean(v.toString());
    }

    private static String emptyToNull(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }

    private ApiResponse<Map<String, Object>> forbidden() {
        return ApiResponse.error(4030, "仅管理员可访问");
    }

    private Optional<ApiResponse<Map<String, Object>>> requireAdmin(User user) {
        return (user == null || !user.isAdmin()) ? Optional.of(forbidden()) : Optional.empty();
    }

    private Optional<ApiResponse<List<Cat>>> requireAdminList(User user) {
        if (user == null || !user.isAdmin()) return Optional.of(ApiResponse.error(4030, "仅管理员可访问"));
        return Optional.empty();
    }

    private Optional<ApiResponse<List<Map<String, Object>>>> requireAdminUserList(User user) {
        if (user == null || !user.isAdmin()) return Optional.of(ApiResponse.error(4030, "仅管理员可访问"));
        return Optional.empty();
    }

    private Optional<ApiResponse<List<Map<String, Object>>>> requireAdminPostList(User user) {
        if (user == null || !user.isAdmin()) return Optional.of(ApiResponse.error(4030, "仅管理员可访问"));
        return Optional.empty();
    }

    private Optional<ApiResponse<List<Map<String, Object>>>> requireAdminAdoptionList(User user) {
        if (user == null || !user.isAdmin()) return Optional.of(ApiResponse.error(4030, "仅管理员可访问"));
        return Optional.empty();
    }

    private Optional<ApiResponse<List<Notice>>> requireAdminNoticeList(User user) {
        if (user == null || !user.isAdmin()) return Optional.of(ApiResponse.error(4030, "仅管理员可访问"));
        return Optional.empty();
    }

    private ApiResponse<Map<String, Object>> ok(String msg) {
        Map<String, Object> data = new HashMap<>();
        data.put("message", msg);
        return ApiResponse.success(data);
    }
}
