package com.brewshop.admin.auth.login;


import com.brewshop.admin.auth.user.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class LoginController {

    private UserService userService;

    public LoginController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String loginForm() {
        return "auth/login";
    }

    @GetMapping("/admin/system/tenants/new")
    public String newTenantForm() {
        return "auth/superadmin";
    }

    @PostMapping("/admin/system/tenants/new")
    public String createNewTenant(String email, String password, String tenantId) {
        userService.createTenant(email, password, tenantId);
        return "redirect:/admin/system/tenants/new";
    }
}
