package com.example.freshmarket.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

// CookieCsrfTokenRepository는 CsrfToken을 지연 로딩(deferred)한다.
// 요청 처리 중 아무도 CsrfToken.getToken()을 호출하지 않으면
// 실제로는 쿠키(XSRF-TOKEN)가 응답에 생성/저장되지 않는다.
// REST API는 서버사이드 뷰(Thymeleaf 등)처럼 토큰을 렌더링하는 지점이 없어서,
// 매 요청마다 이 필터가 강제로 getToken()을 호출해 쿠키가 내려가도록 만든다.
public class CsrfCookieFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                     FilterChain filterChain) throws ServletException, IOException {
        CsrfToken csrfToken = (CsrfToken) request.getAttribute("_csrf");
        csrfToken.getToken();

        filterChain.doFilter(request, response);
    }
}
