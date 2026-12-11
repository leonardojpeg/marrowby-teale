package com.marrowbyteale.admin;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Admin pages (design §8.1, P7). Like the player pages they are shells: every change goes through
 * {@code /api/admin/**}, which requires an ADMIN Bearer token, so a player who opens the page sees nothing it can use.
 */
@Controller
public class AdminPageController {

    @GetMapping("/admin")
    public String index() {
        return "admin/index";
    }

    @GetMapping("/admin/content")
    public String content() {
        return "admin/content";
    }
}
