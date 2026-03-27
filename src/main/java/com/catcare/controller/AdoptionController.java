package com.catcare.controller;

import com.catcare.entity.AdoptionApplication;
import com.catcare.entity.Cat;
import com.catcare.entity.User;
import com.catcare.service.AdoptionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Controller
@RequestMapping("/adoptions")
public class AdoptionController {

    private final AdoptionService adoptionService;

    public AdoptionController(AdoptionService adoptionService) {
        this.adoptionService = adoptionService;
    }

    @GetMapping
    public String list(@ModelAttribute("currentUser") User currentUser, Model model) {
        List<Cat> cats = adoptionService.findCatsAvailableForAdoption();
        Set<Long> appliedCatIds = adoptionService.getAppliedCatIds(currentUser);
        List<AdoptionApplication> myApplications = adoptionService.findMyApplications(currentUser);
        model.addAttribute("cats", cats);
        model.addAttribute("appliedCatIds", appliedCatIds);
        model.addAttribute("myApplications", myApplications);
        return "adoptions";
    }

    @PostMapping("/apply/{catId}")
    public String apply(@PathVariable Long catId,
                        @ModelAttribute("currentUser") User currentUser,
                        @RequestParam String applicantName,
                        @RequestParam String phone,
                        @RequestParam(required = false) String address,
                        @RequestParam(required = false) String reason,
                        RedirectAttributes ra) {
        if (currentUser == null) {
            ra.addFlashAttribute("error", "请先登录后再申请领养");
            return "redirect:/login?from=/adoptions";
        }
        Optional<String> err = adoptionService.apply(catId, currentUser, applicantName, phone, address, reason);
        if (err.isPresent()) {
            ra.addFlashAttribute("error", err.get());
            return "redirect:/adoptions";
        }
        ra.addFlashAttribute("message", "申请已提交，请等待审核");
        return "redirect:/adoptions";
    }
}
