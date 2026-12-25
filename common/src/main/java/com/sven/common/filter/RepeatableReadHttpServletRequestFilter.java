package com.sven.common.filter;

import java.io.IOException;

import org.springframework.web.filter.OncePerRequestFilter;

import com.sven.common.config.RepeatableReadHttpServletRequestWrapper;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class RepeatableReadHttpServletRequestFilter extends OncePerRequestFilter {
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        if (request instanceof HttpServletRequest httpRequest && !(request instanceof RepeatableReadHttpServletRequestWrapper)) {
            filterChain.doFilter(new RepeatableReadHttpServletRequestWrapper(httpRequest), response);
        } else {
            filterChain.doFilter(request, response);
        }
    }

}
