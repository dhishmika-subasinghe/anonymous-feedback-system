package com.sliit.feedback.web;

import com.sliit.feedback.domain.user.User;
import com.sliit.feedback.domain.user.UserRole;
import com.sliit.feedback.exception.InvalidCredentialsException;
import com.sliit.feedback.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.ui.Model;

/** Signs staff into the correct administrator or Dean workspace. */
@Controller
public class LoginController {
    private final AuthService authService;
    private final boolean demoSeedEnabled;
    private final boolean showDemoLoginHint;
    private final String adminEmail;
    private final String adminPassword;
    private final String deanEmail;
    private final String deanPassword;

    /** Creates the login controller with staff authentication rules.
     * @param authService service that verifies staff credentials
     */
    public LoginController(AuthService authService,
            @Value("${feedback.demo.seed:false}") boolean demoSeedEnabled,
            @Value("${feedback.demo.login-hint:false}") boolean showDemoLoginHint,
            @Value("${feedback.bootstrap.admin-email:}") String adminEmail,
            @Value("${feedback.bootstrap.admin-password:}") String adminPassword,
            @Value("${feedback.bootstrap.dean-email:}") String deanEmail,
            @Value("${feedback.bootstrap.dean-password:}") String deanPassword) {
        this.authService = authService;
        this.demoSeedEnabled = demoSeedEnabled;
        this.showDemoLoginHint = showDemoLoginHint;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
        this.deanEmail = deanEmail;
        this.deanPassword = deanPassword;
    }

    /** Shows the staff sign-in page.
     * @return the sign-in page name
     */
    @GetMapping("/login")
    public String loginPage(Model model) {
        // Only a disposable, explicitly enabled demo may reveal its temporary sign-in details.
        if (demoSeedEnabled && showDemoLoginHint
                && !adminEmail.isBlank() && !adminPassword.isBlank()
                && !deanEmail.isBlank() && !deanPassword.isBlank()) {
            model.addAttribute("demoAdminEmail", adminEmail);
            model.addAttribute("demoAdminPassword", adminPassword);
            model.addAttribute("demoDeanEmail", deanEmail);
            model.addAttribute("demoDeanPassword", deanPassword);
        }
        return "login";
    }

    /** Authenticates a staff member and starts a new web session.
     * @param email email address entered on the sign-in form
     * @param password password entered on the sign-in form
     * @param request current web request used to establish a session
     * @param redirectAttributes messages shown if sign-in fails
     * @return a redirect to the role-specific home page or sign-in page
     */
    @PostMapping("/login")
    public String login(@RequestParam String email, @RequestParam String password,
                        HttpServletRequest request, RedirectAttributes redirectAttributes) {
        try {
            User user = authService.authenticate(email, password);
            request.getSession(true);
            request.changeSessionId();
            HttpSession session = request.getSession(true);
            session.setAttribute("staffUserId", user.getId());
            session.setAttribute("staffName", user.getName());
            session.setAttribute("staffRole", user.getRole().name());
            return user.getRole() == UserRole.DEAN ? "redirect:/dean/reports" : "redirect:/admin/questions";
        } catch (InvalidCredentialsException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
            return "redirect:/login";
        }
    }

    /** Ends the signed-in staff session.
     * @param session current staff session to invalidate
     * @return a redirect to the sign-in page
     */
    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
