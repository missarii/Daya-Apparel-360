package com.daya.erp.security;

import com.daya.erp.common.audit.AuditService;
import com.daya.erp.common.exception.BusinessException;
import com.daya.erp.common.response.ApiResponse;
import com.daya.erp.organization.ErpUser;
import com.daya.erp.organization.ErpUserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final ErpUserRepository userRepo;
    private final PasswordEncoder encoder;
    private final JwtUtil jwtUtil;
    private final AuditService auditService;

    public AuthController(ErpUserRepository userRepo, PasswordEncoder encoder, JwtUtil jwtUtil, AuditService auditService) {
        this.userRepo = userRepo;
        this.encoder = encoder;
        this.jwtUtil = jwtUtil;
        this.auditService = auditService;
    }

    public static class LoginRequest {
        @NotBlank(message = "Username is required")
        public String username;
        @NotBlank(message = "Password is required")
        public String password;
    }

    @PostMapping("/login")
    public ApiResponse<Map<String, Object>> login(@Valid @RequestBody LoginRequest req) {
        ErpUser user = userRepo.findByUsername(req.username.trim())
                .orElseThrow(() -> new BusinessException(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS", "Invalid username or password"));
        if (!user.isActive()) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "USER_INACTIVE", "User account is inactive");
        }
        if (!encoder.matches(req.password, user.getPasswordHash())) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS", "Invalid username or password");
        }
        String token = jwtUtil.generateToken(user.getUsername(), user.getRoleCode());
        auditService.logAction("LOGIN", "USER", user.getId(), "User logged in with role " + user.getRoleCode());

        Map<String, Object> payload = new LinkedHashMap<String, Object>();
        payload.put("token", token);
        payload.put("user", user);
        return ApiResponse.ok("Authentication successful", payload);
    }

    @GetMapping("/me")
    public ApiResponse<ErpUser> me() {
        String username = auditService.currentUsername();
        ErpUser user = userRepo.findByUsername(username)
                .orElseThrow(() -> new BusinessException(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "Not authenticated"));
        return ApiResponse.ok(user);
    }

    @GetMapping("/roles")
    public ApiResponse<List<Map<String, String>>> listAvailableRoleAccounts() {
        List<Map<String, String>> list = userRepo.findAll().stream().map(u -> {
            Map<String, String> m = new LinkedHashMap<String, String>();
            m.put("username", u.getUsername());
            m.put("fullName", u.getFullName());
            m.put("roleCode", u.getRoleCode());
            m.put("departmentCode", u.getDepartmentCode());
            return m;
        }).collect(Collectors.toList());
        return ApiResponse.ok(list);
    }
}
// security update on 2024-09-20
// security update on 2024-02-01
// security update on 2024-09-27
