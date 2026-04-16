package com.relayfreight.auth;
import com.relayfreight.core.Utils;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.io.IOException;

@Component
public class JwtFilter implements Filter {
    @Autowired Utils utils;
    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        String path = request.getRequestURI();
        if (path.startsWith("/api/auth/register") || path.startsWith("/api/auth/login")
                || path.startsWith("/ws") || request.getMethod().equals("OPTIONS")) {
            chain.doFilter(req, res); return;
        }
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) { response.sendError(401, "Unauthorized"); return; }
        String token = header.substring(7);
        if (!utils.validateToken(token)) { response.sendError(401, "Invalid token"); return; }
        request.setAttribute("userId", utils.extractUserId(token));
        request.setAttribute("userRole", utils.extractRole(token));
        request.setAttribute("userEmail", utils.extractEmail(token));
        chain.doFilter(req, res);
    }
}
