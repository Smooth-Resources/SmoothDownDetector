package com.smoothresources.smoothdowndetector.keepalive.security.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import com.smoothresources.smoothdowndetector.core.config.YAMLFile;
import com.smoothresources.smoothdowndetector.keepalive.SmoothDownDetectorApp;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class URLFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(@NotNull HttpServletRequest request, @NotNull HttpServletResponse response, @NotNull FilterChain filterChain) throws ServletException, IOException {
        String url = request.getRequestURL().toString();
        YAMLFile config = SmoothDownDetectorApp.getConfig();
        String requiredURL = config.get("keepalive", "url").getString("url is undefined in config.yml");

        if (config.get("debug").getBoolean()) {
            System.out.println("Received request from URL: " + url);
        }

        if (!url.startsWith(requiredURL)) {
            if (config.get("debug").getBoolean()) {
                System.out.println("Invalid URL (required " + requiredURL + ").");
            }

            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid URL (required " + requiredURL + ").");
            return;
        }

        filterChain.doFilter(request, response);
    }
}
