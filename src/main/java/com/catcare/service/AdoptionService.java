package com.catcare.service;

import com.catcare.entity.AdoptionApplication;
import com.catcare.entity.Cat;
import com.catcare.entity.User;
import com.catcare.repository.AdoptionRepository;
import com.catcare.repository.CatRepository;
import com.catcare.utils.PhoneValidator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AdoptionService {

    public static final String STATUS_PENDING = "待领养";
    public static final String STATUS_ADOPTED = "已领养";

    private final CatRepository catRepository;
    private final AdoptionRepository adoptionRepository;

    public AdoptionService(CatRepository catRepository, AdoptionRepository adoptionRepository) {
        this.catRepository = catRepository;
        this.adoptionRepository = adoptionRepository;
    }

    public List<Cat> findCatsAvailableForAdoption() {
        return catRepository.findByAdoptionStatusOrderByIdDesc(STATUS_PENDING);
    }

    public Optional<Cat> findCatById(Long id) {
        return catRepository.findById(id);
    }

    public boolean hasApplied(Long catId, Long userId) {
        return userId != null && adoptionRepository.existsByCatIdAndUserId(catId, userId);
    }

    public Set<Long> getAppliedCatIds(User user) {
        if (user == null) return Set.of();
        return adoptionRepository.findByUserIdOrderByCreatedAtDesc(user.getId()).stream()
                .map(a -> a.getCat().getId())
                .collect(Collectors.toSet());
    }

    /** 当前用户的领养申请列表（用于「我的领养申请状态」展示） */
    public List<AdoptionApplication> findMyApplications(User user) {
        if (user == null) return List.of();
        return adoptionRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
    }

    @Transactional
    public Optional<String> apply(Long catId, User user, String applicantName, String phone, String address, String reason) {
        if (user == null) return Optional.of("请先登录");
        Optional<Cat> catOpt = catRepository.findById(catId);
        if (catOpt.isEmpty()) return Optional.of("猫咪不存在");
        Cat cat = catOpt.get();
        if (!STATUS_PENDING.equals(cat.getAdoptionStatus())) {
            return Optional.of("该猫咪当前不可领养");
        }
        if (adoptionRepository.existsByCatIdAndUserId(catId, user.getId())) {
            return Optional.of("您已提交过该猫咪的领养申请");
        }
        if (applicantName == null || applicantName.trim().isEmpty()) return Optional.of("请填写申请人姓名");
        if (phone == null || phone.trim().isEmpty()) return Optional.of("请填写联系电话");
        if (!PhoneValidator.isValid(phone)) return Optional.of("联系电话格式不正确，请输入 11 位数字手机号");
        AdoptionApplication app = new AdoptionApplication();
        app.setCat(cat);
        app.setUser(user);
        app.setApplicantName(applicantName.trim());
        app.setPhone(phone.trim());
        app.setAddress(address != null ? address.trim() : "");
        app.setReason(reason != null ? reason.trim() : "");
        app.setStatus("待审核");
        app.setCreatedAt(java.time.LocalDateTime.now());
        adoptionRepository.save(app);
        return Optional.empty();
    }

    /** 管理员：查询所有领养申请（按时间倒序） */
    public List<AdoptionApplication> findAllApplications() {
        return adoptionRepository.findAllOrderByCreatedAtDesc();
    }

    /** 管理员：通过领养申请 */
    @Transactional
    public Optional<String> approve(Long applicationId) {
        Optional<AdoptionApplication> opt = adoptionRepository.findById(applicationId);
        if (opt.isEmpty()) return Optional.of("申请不存在");
        AdoptionApplication app = opt.get();
        if (!"待审核".equals(app.getStatus())) return Optional.of("该申请已处理");
        app.setStatus("已通过");
        Cat cat = app.getCat();
        cat.setAdoptionStatus(STATUS_ADOPTED);
        cat.setAdoptionTime(LocalDateTime.now());
        cat.setAdopterInfo(app.getApplicantName() + " " + app.getPhone());
        adoptionRepository.save(app);
        return Optional.empty();
    }

    /** 管理员：拒绝领养申请 */
    @Transactional
    public Optional<String> reject(Long applicationId) {
        Optional<AdoptionApplication> opt = adoptionRepository.findById(applicationId);
        if (opt.isEmpty()) return Optional.of("申请不存在");
        AdoptionApplication app = opt.get();
        if (!"待审核".equals(app.getStatus())) return Optional.of("该申请已处理");
        app.setStatus("已拒绝");
        adoptionRepository.save(app);
        return Optional.empty();
    }
}
