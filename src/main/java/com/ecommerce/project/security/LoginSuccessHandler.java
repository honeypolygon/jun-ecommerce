package com.ecommerce.project.security;

import java.io.IOException;
import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import com.ecommerce.project.dto.LoginHistoryDTO;
import com.ecommerce.project.dto.UserDTO;
import com.ecommerce.project.mappers.UserMapper;
import com.ecommerce.project.service.UserService;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class LoginSuccessHandler implements AuthenticationSuccessHandler {

    private final UserService userService;
    private final UserMapper userMapper;

    public LoginSuccessHandler(UserService userService,  UserMapper userMapper){
        this.userService = userService;
        this.userMapper = userMapper;
    }

//    @Override
//     public void onAuthenticationSuccess(HttpServletRequest request,
//                                         HttpServletResponse response,
//                                         Authentication authentication)
//             throws IOException, ServletException {

//         String userId = authentication.getName();
//         String ip = request.getRemoteAddr();
//         String userAgent = request.getHeader("User-Agent");


//         String browser = "unknown";
//         if (userAgent.contains("Trident")) browser = "ie";
//         else if (userAgent.contains("Edge")) browser = "edge";
//         else if (userAgent.contains("Whale")) browser = "whale";
//         else if (userAgent.contains("OPR") || userAgent.contains("Opera")) browser = "opera";
//         else if (userAgent.contains("Firefox")) browser = "firefox";
//         else if (userAgent.contains("Safari") && !userAgent.contains("Chrome")) browser = "safari";
//         else if (userAgent.contains("Chrome")) browser = "chrome";

//         // DB에서 사용자 정보 조회 (id 필요)
//         UserDTO dto = userMapper.loginUserInfo(userId);
//         if (dto != null) {
//             LoginHistoryDTO history = new LoginHistoryDTO();
//             history.setUserSeq(dto.getId());
//             history.setLoginIp(ip);
//             history.setLoginBrowser(browser);

//             userService.saveLoginHistory(history);

//             request.getSession().setAttribute("loginUser", dto);
//         }

//         // 기본 리다이렉션
//         response.sendRedirect("/");
//     }
@Override
public void onAuthenticationSuccess(HttpServletRequest request,
                                     HttpServletResponse response,
                                     Authentication authentication)
        throws IOException, ServletException {

    String userId = null;
    UserDTO dto = null;

    if (authentication.getPrincipal() instanceof org.springframework.security.core.userdetails.User user) {
        // 일반 로그인
        userId = user.getUsername();
        dto = userMapper.loginUserInfo(userId);

    } else if (authentication.getPrincipal() instanceof org.springframework.security.oauth2.core.user.OAuth2User oAuth2User) {
        // OAuth2 로그인
        Map<String, Object> attributes = oAuth2User.getAttributes();

        if (attributes.containsKey("kakao_account")) {
                Map<String, Object> kakaoAccount = (Map<String, Object>) attributes.get("kakao_account");
                String email = (String) kakaoAccount.get("email");

                userId = email;
                dto = userMapper.loginUserInfo(email); // DB 조회
            }
        }

        // 세션에 로그인 정보 저장
        if (dto != null) {
            String ip = request.getRemoteAddr();
            String userAgent = request.getHeader("User-Agent");

            String browser = "unknown";
            if (userAgent.contains("Trident")) browser = "ie";
            else if (userAgent.contains("Edge")) browser = "edge";
            else if (userAgent.contains("Whale")) browser = "whale";
            else if (userAgent.contains("OPR") || userAgent.contains("Opera")) browser = "opera";
            else if (userAgent.contains("Firefox")) browser = "firefox";
            else if (userAgent.contains("Safari") && !userAgent.contains("Chrome")) browser = "safari";
            else if (userAgent.contains("Chrome")) browser = "chrome";

            LoginHistoryDTO history = new LoginHistoryDTO();
            history.setUserSeq(dto.getId());
            history.setLoginIp(ip);
            history.setLoginBrowser(browser);

            userService.saveLoginHistory(history);
            request.getSession().setAttribute("loginUser", dto); // ✅ 핵심: 세션 저장
        }

        // 홈으로 리다이렉트
        response.sendRedirect("/");
    }
}