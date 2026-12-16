
package com.ticket_booking.utils.oauth2;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import com.ticket_booking.entity.User;
import com.ticket_booking.enums.ErrorCode;
import com.ticket_booking.exception.ApiException;
import com.ticket_booking.security.user.CustomOAuth2User;
import com.ticket_booking.security.user.CustomUserDetails;
import com.ticket_booking.security.user.CustomUserDetailsService;
import com.ticket_booking.service.cookie.CookieService;
import com.ticket_booking.service.jwt.JwtService;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
@RequiredArgsConstructor
public class OAuth2AuthenticationSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final CookieService cookieService;
    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;

    @Value("${spring.security.oauth2.redirect-url}")
    private String redirectUri;

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication)
            throws IOException, ServletException {

        if (response.isCommitted()) {
            log.debug("Response has already been committed");
            return;
        }

        try {
            // 1. Lấy thông tin user từ OAuth2
            CustomOAuth2User principal = (CustomOAuth2User) authentication.getPrincipal();

            User user = principal.getUser();

            if (user == null) {
                throw new ApiException(ErrorCode.INVALID_CREDENTIALS);
            }

            // 2. Kiểm tra trạng thái tài khoản
            if (!user.isActive()) {
                throw new ApiException(ErrorCode.USER_BANNED);
            }

            // 3. Tạo UserDetails
            CustomUserDetails userDetails = CustomUserDetails.buildUserDetails(user);

            // 4. Tạo refresh token
            String refreshToken = jwtService.generateRefreshToken(userDetails);

            // 5. Lưu refresh token vào cookie
            cookieService.setRefreshTokenCookie(response, refreshToken);

            log.info("User {} logged in via OAuth2", user.getEmail());

            // 6. Redirect về frontend
            String targetUrl = UriComponentsBuilder
                    .fromUriString(redirectUri)
                    .build()
                    .toUriString();

            log.debug("Redirecting to: {}", targetUrl);

            getRedirectStrategy().sendRedirect(
                    request,
                    response,
                    targetUrl
            );

        } catch (ApiException e) {
            log.warn(
                    "OAuth2 login failed: code={}, message={}",
                    e.getErrorCode(),
                    e.getMessage()
            );

            if (!response.isCommitted()) {
                response.sendError(
                        HttpServletResponse.SC_UNAUTHORIZED
                );
            }

        } catch (Exception e) {
            log.error("Unexpected OAuth2 error", e);

            if (!response.isCommitted()) {
                response.sendError(
                        HttpServletResponse.SC_INTERNAL_SERVER_ERROR
                );
            }
        }
    }
}
