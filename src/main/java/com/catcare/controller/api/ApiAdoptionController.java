package com.catcare.controller.api;

import com.catcare.common.ApiResponse;
import com.catcare.common.UserPermissionChecks;
import com.catcare.dto.api.ApiDtoMapper;
import com.catcare.entity.AdoptionApplication;
import com.catcare.entity.Cat;
import com.catcare.entity.User;
import com.catcare.repository.UserRepository;
import com.catcare.service.AdoptionService;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/adoptions")
public class ApiAdoptionController {

    private final AdoptionService adoptionService;
    private final UserRepository userRepository;

    public ApiAdoptionController(AdoptionService adoptionService, UserRepository userRepository) {
        this.adoptionService = adoptionService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public ApiResponse<Map<String, Object>> list(@RequestParam(required = false) String name,
                                                 @RequestParam(required = false) String coatColor,
                                                 @ModelAttribute("currentUser") User currentUser) {
        List<Cat> cats = adoptionService.findCatsAvailableForAdoption();
        TreeSet<String> coatColors = cats.stream()
                .map(Cat::getCoatColor)
                .filter(c -> c != null && !c.trim().isEmpty())
                .collect(Collectors.toCollection(TreeSet::new));

        String q = name != null ? name.trim() : "";
        String coat = coatColor != null ? coatColor.trim() : "";
        List<Cat> filtered = cats.stream()
                .filter(c -> q.isEmpty()
                        || (c.getName() != null && c.getName().toLowerCase().contains(q.toLowerCase())))
                .filter(c -> coat.isEmpty()
                        || (c.getCoatColor() != null && c.getCoatColor().equals(coat)))
                .collect(Collectors.toList());

        Set<Long> appliedCatIds = adoptionService.getAppliedCatIds(currentUser);
        List<AdoptionApplication> myApplications = adoptionService.findMyApplications(currentUser);

        Map<String, Object> data = new HashMap<>();
        data.put("loggedIn", currentUser != null);
        data.put("currentUsername", currentUser != null ? currentUser.getUsername() : null);
        data.put("cats", filtered.stream().map(ApiDtoMapper::toCatDto).collect(Collectors.toList()));
        data.put("coatColors", new java.util.ArrayList<>(coatColors));
        data.put("appliedCatIds", appliedCatIds);
        data.put("myApplications", myApplications.stream().map(this::toMyApplicationItem).collect(Collectors.toList()));
        return ApiResponse.success(data);
    }

    @GetMapping("/mine")
    public ApiResponse<List<Map<String, Object>>> mine(@ModelAttribute("currentUser") User currentUser) {
        if (currentUser == null) {
            return ApiResponse.error(4010, "请先登录");
        }
        List<Map<String, Object>> list = adoptionService.findMyApplications(currentUser).stream()
                .map(this::toMyApplicationItem)
                .collect(Collectors.toList());
        return ApiResponse.success(list);
    }

    @PostMapping("/apply/{catId}")
    public ApiResponse<Map<String, Object>> apply(@PathVariable Long catId,
                                                  @ModelAttribute("currentUser") User currentUser,
                                                  @RequestParam String applicantName,
                                                  @RequestParam String phone,
                                                  @RequestParam(required = false) String address,
                                                  @RequestParam(required = false) String reason) {
        if (currentUser == null) {
            return ApiResponse.error(4010, "请先登录后再申请领养");
        }
        Optional<String> deny = UserPermissionChecks.ensureAdoption(userRepository, currentUser);
        if (deny.isPresent()) {
            return ApiResponse.error(4032, deny.get());
        }
        Optional<String> err = adoptionService.apply(catId, currentUser, applicantName, phone, address, reason);
        if (err.isPresent()) {
            return ApiResponse.error(4003, err.get());
        }
        Map<String, Object> data = new HashMap<>();
        data.put("message", "申请已提交，请等待审核");
        return ApiResponse.success(data);
    }

    @GetMapping("/admin/applications")
    public ApiResponse<List<Map<String, Object>>> adminList(@ModelAttribute("currentUser") User currentUser) {
        if (currentUser == null || !currentUser.isAdmin()) {
            return ApiResponse.error(4030, "仅管理员可查看");
        }
        List<Map<String, Object>> list = adoptionService.findAllApplications().stream()
                .map(this::toAdminApplicationItem)
                .collect(Collectors.toList());
        return ApiResponse.success(list);
    }

    @PostMapping("/admin/applications/{id}/approve")
    public ApiResponse<Map<String, Object>> adminApprove(@PathVariable Long id,
                                                         @ModelAttribute("currentUser") User currentUser) {
        if (currentUser == null || !currentUser.isAdmin()) {
            return ApiResponse.error(4030, "仅管理员可操作");
        }
        Optional<String> err = adoptionService.approve(id);
        if (err.isPresent()) return ApiResponse.error(4004, err.get());
        Map<String, Object> data = new HashMap<>();
        data.put("message", "已通过该领养申请");
        return ApiResponse.success(data);
    }

    @PostMapping("/admin/applications/{id}/reject")
    public ApiResponse<Map<String, Object>> adminReject(@PathVariable Long id,
                                                        @ModelAttribute("currentUser") User currentUser) {
        if (currentUser == null || !currentUser.isAdmin()) {
            return ApiResponse.error(4030, "仅管理员可操作");
        }
        Optional<String> err = adoptionService.reject(id);
        if (err.isPresent()) return ApiResponse.error(4005, err.get());
        Map<String, Object> data = new HashMap<>();
        data.put("message", "已拒绝该领养申请");
        return ApiResponse.success(data);
    }

    private Map<String, Object> toMyApplicationItem(AdoptionApplication app) {
        Map<String, Object> data = new HashMap<>();
        data.put("id", app.getId());
        data.put("catId", app.getCat() != null ? app.getCat().getId() : null);
        data.put("catName", app.getCat() != null ? app.getCat().getName() : "-");
        data.put("status", app.getStatus());
        data.put("createdAt", app.getCreatedAt());
        return data;
    }

    private Map<String, Object> toAdminApplicationItem(AdoptionApplication app) {
        Map<String, Object> data = toMyApplicationItem(app);
        data.put("applicantName", app.getApplicantName());
        data.put("phone", app.getPhone());
        data.put("address", app.getAddress());
        data.put("reason", app.getReason());
        data.put("userId", app.getUser() != null ? app.getUser().getId() : null);
        data.put("username", app.getUser() != null ? app.getUser().getUsername() : null);
        return data;
    }
}
