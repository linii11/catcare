package com.catcare.controller;

import com.catcare.dto.PostWithStats;
import com.catcare.entity.AdoptionApplication;
import com.catcare.entity.Cat;
import com.catcare.entity.Notice;
import com.catcare.entity.User;
import com.catcare.repository.AdoptionRepository;
import com.catcare.repository.CatRepository;
import com.catcare.repository.NoticeRepository;
import com.catcare.repository.PostRepository;
import com.catcare.repository.UserRepository;
import com.catcare.service.AdoptionService;
import com.catcare.service.CatService;
import com.catcare.service.NoticeService;
import com.catcare.service.PostService;
import com.catcare.utils.FileUploadUtil;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * 管理员后台。路径 /admin/** 由 LoginInterceptor 拦截，仅管理员可访问。
 */
@Controller
@RequestMapping("/admin")
public class AdminController {

    private static final DateTimeFormatter ADOPTION_TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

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

    public AdminController(AdoptionService adoptionService, NoticeService noticeService,
                           CatService catService, PostService postService, FileUploadUtil fileUploadUtil,
                           CatRepository catRepository, UserRepository userRepository,
                           PostRepository postRepository, NoticeRepository noticeRepository,
                           AdoptionRepository adoptionRepository) {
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
    }

    @GetMapping
    public String index(Model model) {
        long catCount = catRepository.count();
        long userCount = userRepository.count();
        long postCount = postRepository.count();
        long pendingAdoptionCount = adoptionRepository.countByStatus("待审核");
        long noticeCount = noticeRepository.count();
        model.addAttribute("activeMenu", "dashboard");
        model.addAttribute("catCount", catCount);
        model.addAttribute("userCount", userCount);
        model.addAttribute("postCount", postCount);
        model.addAttribute("pendingAdoptionCount", pendingAdoptionCount);
        model.addAttribute("noticeCount", noticeCount);
        model.addAttribute("systemLogs", List.of(
                "系统启动完成，后台模块状态正常",
                "统计快照：猫咪 " + catCount + " 条，用户 " + userCount + " 人，动态 " + postCount + " 条",
                "审核队列：待审核领养申请 " + pendingAdoptionCount + " 条",
                "内容中心：公告总数 " + noticeCount + " 条",
                "访问来源：管理员从登录页进入后台首页"
        ));
        model.addAttribute("logTime", LocalDateTime.now());
        return "admin/index";
    }

    @GetMapping("/stats")
    public String stats(Model model) {
        model.addAttribute("activeMenu", "stats");
        model.addAttribute("catCount", catRepository.count());
        model.addAttribute("userCount", userRepository.count());
        model.addAttribute("postCount", postRepository.count());
        model.addAttribute("pendingAdoptionCount", adoptionRepository.countByStatus("待审核"));
        model.addAttribute("approvedAdoptionCount", adoptionRepository.countByStatus("已通过"));
        model.addAttribute("rejectedAdoptionCount", adoptionRepository.countByStatus("已拒绝"));
        model.addAttribute("noticeCount", noticeRepository.count());
        return "admin/stats";
    }

    /** 猫咪管理列表 */
    @GetMapping("/cats")
    public String cats(Model model) {
        model.addAttribute("activeMenu", "cats");
        model.addAttribute("cats", catRepository.findAllByOrderByIdDesc());
        return "admin/cats";
    }

    @GetMapping("/cats/new")
    public String newCatForm(Model model) {
        model.addAttribute("activeMenu", "cats");
        model.addAttribute("cat", new Cat());
        model.addAttribute("formTitle", "新增猫咪");
        return "admin/cat-form";
    }

    @GetMapping("/cats/{id}/edit")
    public String editCatForm(@PathVariable Long id, Model model, RedirectAttributes ra) {
        Optional<Cat> cat = catService.findById(id);
        if (cat.isEmpty()) {
            ra.addFlashAttribute("error", "未找到该猫咪");
            return "redirect:/admin/cats";
        }
        model.addAttribute("activeMenu", "cats");
        model.addAttribute("cat", cat.get());
        model.addAttribute("formTitle", "编辑猫咪");
        return "admin/cat-form";
    }

    @PostMapping("/cats/save")
    public String saveCat(@RequestParam(required = false) Long id,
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
                          @RequestParam(required = false) String adoptionNote,
                          @RequestParam(required = false) String status,
                          @RequestParam(required = false) String adoptionTime,
                          @RequestParam(required = false) Boolean hot,
                          @RequestParam(required = false) MultipartFile coverImage,
                          RedirectAttributes ra) {
        if (name == null || name.isBlank()) {
            ra.addFlashAttribute("error", "猫咪名称不能为空");
            return id != null ? "redirect:/admin/cats/" + id + "/edit" : "redirect:/admin/cats/new";
        }
        Cat cat;
        if (id != null && catRepository.existsById(id)) {
            cat = catRepository.findById(id).orElseThrow();
        } else {
            cat = new Cat();
        }
        cat.setName(name.trim());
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
        cat.setAdoptionNote(emptyToNull(adoptionNote));
        cat.setStatus(emptyToNull(status));
        cat.setHot(Boolean.TRUE.equals(hot));
        cat.setAdoptionTime(parseAdoptionTime(adoptionTime));

        if (coverImage != null && !coverImage.isEmpty()) {
            String url = fileUploadUtil.saveCatCoverImage(coverImage);
            if (url != null) {
                cat.setCoverImageUrl(url);
            }
        }

        catService.save(cat);
        ra.addFlashAttribute("message", id != null ? "已保存修改" : "已新增猫咪");
        return "redirect:/admin/cats";
    }

    @PostMapping("/cats/{id}/delete")
    public String deleteCat(@PathVariable Long id, RedirectAttributes ra) {
        if (!catRepository.existsById(id)) {
            ra.addFlashAttribute("error", "未找到该猫咪");
            return "redirect:/admin/cats";
        }
        catService.deleteById(id);
        ra.addFlashAttribute("message", "已删除该猫咪档案及相关领养申请记录");
        return "redirect:/admin/cats";
    }

    /** 领养审核列表 */
    @GetMapping("/adoptions")
    public String adoptions(Model model) {
        model.addAttribute("activeMenu", "adoptions");
        List<AdoptionApplication> applications = adoptionService.findAllApplications();
        model.addAttribute("applications", applications);
        return "admin/adoptions";
    }

    @PostMapping("/adoptions/{id}/approve")
    public String approve(@PathVariable Long id, RedirectAttributes ra) {
        Optional<String> err = adoptionService.approve(id);
        if (err.isPresent()) {
            ra.addFlashAttribute("error", err.get());
        } else {
            ra.addFlashAttribute("message", "已通过该领养申请");
        }
        return "redirect:/admin/adoptions";
    }

    @PostMapping("/adoptions/{id}/reject")
    public String reject(@PathVariable Long id, RedirectAttributes ra) {
        Optional<String> err = adoptionService.reject(id);
        if (err.isPresent()) {
            ra.addFlashAttribute("error", err.get());
        } else {
            ra.addFlashAttribute("message", "已拒绝该领养申请");
        }
        return "redirect:/admin/adoptions";
    }

    /** 用户管理 */
    @GetMapping("/users")
    public String users(Model model) {
        model.addAttribute("activeMenu", "users");
        model.addAttribute("users", userRepository.findAll());
        return "admin/users";
    }

    /** 互动社区：动态列表与删除 */
    @GetMapping("/posts")
    public String posts(Model model) {
        model.addAttribute("activeMenu", "posts");
        List<PostWithStats> list = postService.findAllForList(null);
        model.addAttribute("posts", list);
        return "admin/posts";
    }

    @PostMapping("/posts/{id}/delete")
    public String deletePost(@PathVariable Long id, RedirectAttributes ra) {
        if (!postRepository.existsById(id)) {
            ra.addFlashAttribute("error", "未找到该动态");
            return "redirect:/admin/posts";
        }
        postService.deletePostById(id);
        ra.addFlashAttribute("message", "已删除该动态及评论、点赞");
        return "redirect:/admin/posts";
    }

    /** 公告管理列表 + 发布 */
    @GetMapping("/notices")
    public String notices(Model model) {
        model.addAttribute("activeMenu", "notices");
        List<Notice> notices = noticeService.getAllNotices();
        model.addAttribute("notices", notices);
        return "admin/notices";
    }

    @PostMapping("/notices")
    public String createNotice(@RequestParam String title,
                               @RequestParam String content,
                               RedirectAttributes ra) {
        if (title == null || title.trim().isEmpty()) {
            ra.addFlashAttribute("error", "公告标题不能为空");
            return "redirect:/admin/notices";
        }
        if (content == null || content.trim().isEmpty()) {
            ra.addFlashAttribute("error", "公告内容不能为空");
            return "redirect:/admin/notices";
        }
        noticeService.create(title, content);
        ra.addFlashAttribute("message", "公告已发布");
        return "redirect:/admin/notices";
    }

    private static String emptyToNull(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }

    private static LocalDateTime parseAdoptionTime(String raw) {
        if (raw == null || raw.isBlank()) return null;
        try {
            return LocalDateTime.parse(raw.trim(), ADOPTION_TIME_FMT);
        } catch (Exception e) {
            return null;
        }
    }
}
