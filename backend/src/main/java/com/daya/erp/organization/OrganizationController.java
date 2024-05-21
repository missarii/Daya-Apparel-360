package com.daya.erp.organization;

import com.daya.erp.common.audit.AuditService;
import com.daya.erp.common.exception.BusinessException;
import com.daya.erp.common.response.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/organization")
public class OrganizationController {

    private final CompanyRepository companyRepo;
    private final FactoryRepository factoryRepo;
    private final DepartmentRepository deptRepo;
    private final ErpUserRepository userRepo;
    private final FiscalPeriodRepository periodRepo;
    private final SystemSettingRepository settingRepo;
    private final PasswordEncoder encoder;
    private final AuditService auditService;

    public OrganizationController(CompanyRepository companyRepo, FactoryRepository factoryRepo,
                                  DepartmentRepository deptRepo, ErpUserRepository userRepo,
                                  FiscalPeriodRepository periodRepo, SystemSettingRepository settingRepo,
                                  PasswordEncoder encoder, AuditService auditService) {
        this.companyRepo = companyRepo;
        this.factoryRepo = factoryRepo;
        this.deptRepo = deptRepo;
        this.userRepo = userRepo;
        this.periodRepo = periodRepo;
        this.settingRepo = settingRepo;
        this.encoder = encoder;
        this.auditService = auditService;
    }

    @GetMapping("/overview")
    public ApiResponse<Map<String, Object>> overview() {
        Map<String, Object> data = new LinkedHashMap<String, Object>();
        data.put("companies", companyRepo.findAll());
        data.put("factories", factoryRepo.findAll());
        data.put("departments", deptRepo.findAll());
        data.put("fiscalPeriods", periodRepo.findAll());
        data.put("settings", settingRepo.findAll());
        return ApiResponse.ok(data);
    }

    @GetMapping("/users")
    @PreAuthorize("hasAnyAuthority('ERP_ADMIN','EXECUTIVE')")
    public ApiResponse<List<ErpUser>> listUsers() {
        return ApiResponse.ok(userRepo.findAll());
    }

    public static class CreateUserRequest {
        @NotBlank public String username;
        @NotBlank public String fullName;
        @NotBlank public String email;
        @NotBlank public String password;
        @NotBlank public String roleCode;
        public String departmentCode = "SALES";
    }

    @PostMapping("/users")
    @PreAuthorize("hasAuthority('ERP_ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<ErpUser> createUser(@Valid @RequestBody CreateUserRequest req) {
        if (userRepo.findByUsername(req.username).isPresent()) {
            throw new BusinessException(HttpStatus.CONFLICT, "DUPLICATE_USERNAME", "Username already exists");
        }
        ErpUser saved = userRepo.save(new ErpUser(req.username, req.fullName, req.email,
                encoder.encode(req.password), req.roleCode, req.departmentCode));
        auditService.logAction("CREATE_USER", "ERP_USER", saved.getId(), "Created user " + saved.getUsername() + " (" + saved.getRoleCode() + ")");
        return ApiResponse.ok("User created", saved);
    }

    @PatchMapping("/fiscal-periods/{id}/toggle")
    @PreAuthorize("hasAnyAuthority('ERP_ADMIN','ACCOUNTANT')")
    public ApiResponse<FiscalPeriod> togglePeriod(@PathVariable Long id) {
        FiscalPeriod fp = periodRepo.findById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", "Fiscal period not found"));
        String old = fp.getStatus();
        fp.setStatus("OPEN".equals(old) ? "CLOSED" : "OPEN");
        periodRepo.save(fp);
        auditService.logStatus("FISCAL_PERIOD", id, old, fp.getStatus(), "Toggled period " + fp.getPeriodCode());
        return ApiResponse.ok("Fiscal period updated", fp);
    }
}
// organization update on 2023-01-10
// organization update on 2023-03-01
// organization update on 2023-10-10
// organization update on 2024-02-02
// organization update on 2024-08-09
// organization update on 2024-10-01
// organization update on 2023-09-08
// organization update on 2024-03-25
// organization update on 2024-05-07
// organization update on 2024-05-21
