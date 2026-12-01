package com.sliit.feedback.web;

import com.sliit.feedback.config.AppSettings;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** Temporary landing page that proves the web layer and configuration work. */
@Controller
public class HomeController {

    private final AppSettings settings;

    public HomeController(AppSettings settings) {
        this.settings = settings;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("minResponses", settings.minResponses());
        return "index";
    }
}
