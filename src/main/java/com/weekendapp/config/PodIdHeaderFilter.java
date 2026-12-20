package com.weekendapp.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/** Adds an X-Pod-Id header to every response. */
@Component
public class PodIdHeaderFilter extends OncePerRequestFilter {

    public static final String HEADER = "X-Pod-Id";

    private final PodInfo podInfo;

    public PodIdHeaderFilter(PodInfo podInfo) {
        this.podInfo = podInfo;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        response.setHeader(HEADER, podInfo.getPodId());
        chain.doFilter(request, response);
    }
}
