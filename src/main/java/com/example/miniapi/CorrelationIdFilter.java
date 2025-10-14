package com.example.miniapi;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.UUID;

@Component
public class CorrelationIdFilter implements Filter {
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        try {
            String cid = UUID.randomUUID().toString();
            MDC.put("cid", cid);
            chain.doFilter(req, res);
        } finally {
            MDC.remove("cid");
        }
    }
}
