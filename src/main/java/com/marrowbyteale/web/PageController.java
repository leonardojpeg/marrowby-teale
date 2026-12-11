package com.marrowbyteale.web;

import jakarta.validation.constraints.Positive;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * The public and player pages (design §8.1). In the slice they are HTML shells without data: every page's module
 * calls the Bearer-protected API with the token kept in {@code sessionStorage}, so the API, not the page, decides
 * what a caller may see. There is no session cookie, so a page itself has nothing to protect.
 */
@Controller
public class PageController {

    @GetMapping("/")
    public String landing() {
        return "public/index";
    }

    @GetMapping("/login")
    public String login() {
        return "public/login";
    }

    @GetMapping("/register")
    public String register() {
        return "public/register";
    }

    @GetMapping("/play")
    public String panel() {
        return "play/panel";
    }

    @GetMapping("/play/runs/{runId}")
    public String run(@PathVariable @Positive long runId, Model model) {
        model.addAttribute("runId", runId);
        return "play/run";
    }

    @GetMapping("/play/shop")
    public String shop() {
        return "play/shop";
    }

    @GetMapping("/play/alchemy")
    public String alchemy() {
        return "play/alchemy";
    }

    @GetMapping("/leaderboards")
    public String leaderboards() {
        return "play/leaderboards";
    }
}
