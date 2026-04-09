package com.example.demo.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.HtmlUtils;

@RestController
@RequestMapping("/xss")
public class XssController {

    private String storedComment = "";

    // Reflected XSS vulnerable
    // Пример:
    // /xss/vuln?input=<script>alert('XSS')</script>
    @GetMapping("/vuln")
    public String reflectedVuln(@RequestParam String input) {
        return "<h2>Hello " + input + "</h2>";
    }

    // Reflected XSS safe
    @GetMapping("/safe")
    public String reflectedSafe(@RequestParam String input) {
        return "<h2>Hello " + HtmlUtils.htmlEscape(input) + "</h2>";
    }

    // Stored XSS vulnerable
    @PostMapping("/store-vuln")
    public String storeVuln(@RequestParam String comment) {
        storedComment = comment;
        return "Stored vulnerable comment";
    }

    @GetMapping("/view-vuln")
    public String viewVuln() {
        return "<div>Comment: " + storedComment + "</div>";
    }

    // Stored XSS safe
    @PostMapping("/store-safe")
    public String storeSafe(@RequestParam String comment) {
        storedComment = HtmlUtils.htmlEscape(comment);
        return "Stored safe comment";
    }

    @GetMapping("/view-safe")
    public String viewSafe() {
        return "<div>Comment: " + storedComment + "</div>";
    }

    @GetMapping("/html-vuln")
    public String htmlVuln(@RequestParam String content) {
        return "<div>" + content + "</div>";
    }

    @GetMapping("/html-safe")
    public String htmlSafe(@RequestParam String content) {
        return "<div>" + org.springframework.web.util.HtmlUtils.htmlEscape(content) + "</div>";
    }

    @GetMapping("/attr-vuln")
    public String attrVuln(@RequestParam String url) {
        return "<a href='" + url + "'>Click me</a>";
    }

    @GetMapping("/attr-safe")
    public String attrSafe(@RequestParam String url) {
        String safeUrl = url.replace("javascript:", "");
        return "<a href='" + safeUrl + "'>Click me</a>";
    }

    @GetMapping("/json-vuln")
    public String jsonVuln(@RequestParam String name) {
        return "{ \"message\": \"Hello " + name + "\" }";
    }
}