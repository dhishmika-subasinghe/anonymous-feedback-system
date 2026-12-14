package com.sliit.feedback.web;

import com.sliit.feedback.config.AppSettings;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** Temporary home page. It shows that the web page and the settings file work. */
@Controller
public class HomeController {

    private final AppSettings settings;

    /** Creates the home page controller.
     * @param settings application settings to display
     */
    public HomeController(AppSettings settings) {
        this.settings = settings;
    }

    /** Displays the application home page.
     * @param model page values to render
     * @return template name
     */
    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("minResponses", settings.getMinResponses());
        return "index";
    }
}
