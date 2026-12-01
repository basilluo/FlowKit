package com.basil.flow.common.permission;

import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
public class UserContextFilter extends OncePerRequestFilter {

    private static final String HEADER_USER_CODE = "X-User-Code";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        try {
            String userCode = request.getHeader(HEADER_USER_CODE);
            if (userCode != null && !userCode.isEmpty()) {
                User user = new User();
                user.setUserCode(userCode);
                UserContext.setUser(user);
            }
            filterChain.doFilter(request, response);
        } finally {
            UserContext.clear();
        }
    }
}
