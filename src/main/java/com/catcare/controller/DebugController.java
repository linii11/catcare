package com.catcare.controller;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * 仅开发环境启用的调试入口。
 */
@Profile("dev")
@Controller
@RequestMapping("/debug")
public class DebugController {

    @GetMapping("/500")
    public String debug500() {
        throw new RuntimeException("Debug 500 page");
    }
}

