package com.catcare.service;

import com.catcare.entity.AdminOperationLog;
import com.catcare.entity.User;
import com.catcare.repository.AdminOperationLogRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class AdminAuditService {

    private static final int MAX_DETAIL = 2000;

    private final AdminOperationLogRepository repository;

    public AdminAuditService(AdminOperationLogRepository repository) {
        this.repository = repository;
    }

    public void log(User admin, String action, String detail) {
        if (admin == null || action == null) return;
        String d = detail != null ? detail : "";
        if (d.length() > MAX_DETAIL) {
            d = d.substring(0, MAX_DETAIL);
        }
        AdminOperationLog log = new AdminOperationLog();
        log.setAdminUserId(admin.getId());
        log.setAdminUsername(admin.getUsername());
        log.setAction(action.trim());
        log.setDetail(d);
        log.setCreatedAt(LocalDateTime.now());
        repository.save(log);
    }

    public Page<AdminOperationLog> page(int page, int size) {
        int p = Math.max(0, page);
        int s = Math.min(50, Math.max(1, size));
        return repository.findAll(PageRequest.of(p, s, Sort.by(Sort.Direction.DESC, "createdAt")));
    }

    public static Map<String, Object> toRow(AdminOperationLog l) {
        Map<String, Object> m = new HashMap<>();
        m.put("id", l.getId());
        m.put("adminUsername", l.getAdminUsername());
        m.put("action", l.getAction());
        m.put("detail", l.getDetail());
        m.put("createdAt", l.getCreatedAt());
        return m;
    }
}
