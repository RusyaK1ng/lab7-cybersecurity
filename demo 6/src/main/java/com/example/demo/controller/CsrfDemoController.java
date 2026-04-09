package com.example.demo.controller;

import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/csrf")
public class CsrfDemoController {

    private String currentEmail = "user@test.com";

    @GetMapping("/profile")
    public Map<String, String> profile() {
        Map<String, String> data = new HashMap<>();
        data.put("email", currentEmail);
        return data;
    }

    // Уязвимый endpoint
    @PostMapping("/change-email-vuln")
    public Map<String, String> changeEmailVuln(@RequestParam String email) {
        currentEmail = email;

        Map<String, String> data = new HashMap<>();
        data.put("message", "Email changed (vulnerable)");
        data.put("email", currentEmail);
        return data;
    }

    // Имитация safe-проверки токена
    @PostMapping("/change-email-safe")
    public Map<String, String> changeEmailSafe(
            @RequestParam String email,
            @RequestHeader(value = "X-CSRF-TOKEN", required = false) String csrfToken
    ) {
        if (csrfToken == null || !csrfToken.equals("demo-csrf-token-123")) {
            throw new RuntimeException("CSRF token is missing or invalid");
        }

        currentEmail = email;

        Map<String, String> data = new HashMap<>();
        data.put("message", "Email changed (safe)");
        data.put("email", currentEmail);
        return data;
    }

    private String password = "1234";

    @PostMapping("/change-password-vuln")
    public String changePasswordVuln(@RequestParam String newPassword) {
        password = newPassword;
        return "Password changed (vulnerable)";
    }

    @PostMapping("/change-password-safe")
    public String changePasswordSafe(
            @RequestParam String newPassword,
            @RequestHeader(value = "X-CSRF-TOKEN", required = false) String token
    ) {
        if (!"demo-csrf-token-123".equals(token)) {
            throw new RuntimeException("CSRF blocked");
        }

        password = newPassword;
        return "Password changed (safe)";
    }

    @PostMapping("/add-user-vuln")
    public String addUserVuln(@RequestParam String name) {
        return "User " + name + " added (vulnerable)";
    }

    @PostMapping("/add-user-safe")
    public String addUserSafe(
            @RequestParam String name,
            @RequestHeader(value = "X-CSRF-TOKEN", required = false) String token
    ) {
        if (!"demo-csrf-token-123".equals(token)) {
            throw new RuntimeException("CSRF blocked");
        }

        return "User " + name + " added (safe)";
    }


    private int balance = 1000;

    @PostMapping("/transfer-vuln")
    public String transferVuln(@RequestParam int amount) {
        balance -= amount;
        return "Transferred " + amount + " (vulnerable). Balance: " + balance;
    }

    @PostMapping("/transfer-safe")
    public String transferSafe(
            @RequestParam int amount,
            @RequestHeader(value = "X-CSRF-TOKEN", required = false) String token
    ) {
        if (!"demo-csrf-token-123".equals(token)) {
            throw new RuntimeException("CSRF blocked");
        }

        balance -= amount;
        return "Transferred " + amount + " (safe). Balance: " + balance;
    }


}