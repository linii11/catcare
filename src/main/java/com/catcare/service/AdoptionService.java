package com.catcare.service;

import com.catcare.entity.AdoptionApplication;
import com.catcare.entity.Cat;
import com.catcare.entity.User;
import com.catcare.repository.AdoptionRepository;
import com.catcare.repository.CatRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AdoptionService {

    public static final String STATUS_PENDING = "待领养";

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
}
