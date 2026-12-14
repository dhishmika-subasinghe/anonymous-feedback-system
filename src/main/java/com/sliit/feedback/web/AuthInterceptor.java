package com.sliit.feedback.web;

import com.sliit.feedback.domain.user.UserRole;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/** Protects staff pages and checks that a signed-in account has the required role. */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    /** Creates the staff access interceptor. */
    public AuthInterceptor() { }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        String path = request.getRequestURI();
        UserRole requiredRole = path.startsWith("/admin/") ? UserRole.ADMINISTRATOR
                : path.startsWith("/dean/") ? UserRole.DEAN : null;
        if (requiredRole == null) return true;

        Object roleValue = request.getSession(false) == null ? null
                : request.getSession(false).getAttribute("staffRole");
        if (roleValue == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }
        if (!requiredRole.name().equals(roleValue.toString())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return false;
        }
        return true;
    }
}
