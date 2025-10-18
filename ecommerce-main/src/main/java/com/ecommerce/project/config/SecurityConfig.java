package com.ecommerce.project.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

import com.ecommerce.project.security.LoginSuccessHandler;
import com.ecommerce.project.service.user.CustomOAuth2UserService;
import com.ecommerce.project.service.user.UserDetailService;

@Configuration
public class SecurityConfig {

    private final UserDetailService userDetailService;
    private final LoginSuccessHandler successHandler;
    private final CustomOAuth2UserService customOAuth2UserService;

    public SecurityConfig(LoginSuccessHandler successHandler, UserDetailService userDetailService,CustomOAuth2UserService customOAuth2UserService) {
        this.successHandler = successHandler;
        this.userDetailService = userDetailService;
        this.customOAuth2UserService = customOAuth2UserService;
    }


    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        //누구나 가능
                        .requestMatchers(
                                "/", "/css/**", "/js/**", "/img/**", "/images/**",
                                "/lib/**", "/tos/**", "/user/**", "/selectuserpopupinfo","/productImage/**",
                                "/uploads/**", "/adminNoticePopup.html", "/user/list","/api/bid/summary/**",
                                "/api/products/**","/api/images/item/**",
                                "/api/items/**",
                                "/api/bid/**",
                                "/api/images/upload","/auth/kakao/join", "/user/kakao-login",
                                "/api/inquiry/**","/api/auctions/**",
                                "/api/board/**"
                        ).permitAll()

                        //로그인 필요
                        .requestMatchers("/item/register").authenticated()
                                                
                        //관리자만 가능
                        .requestMatchers("/admin/**").hasAnyRole("ADMIN")
                        .anyRequest().authenticated()
                )
                //보안을 유지하면서 동일 출처에서 iframe 허용
                //주로 내부 도구(H2 DB 콘솔, 관리자 페이지 등)가 iframe을 사용하는 경우 필요(약관동의:"/tos/**")
                .headers(headers -> headers
                        .frameOptions(frame -> frame.sameOrigin())
                )
                .formLogin(form -> form
                        .loginPage("/user/login")
                        .loginProcessingUrl("/user/login")
                        .successHandler(successHandler)
                        .failureUrl("/user/login?error=true")
                        .permitAll()
                )
                .oauth2Login(oauth2 -> oauth2
                        .loginPage("/user/kakao-login")
                        .userInfoEndpoint(userInfo -> userInfo
                        .userService(customOAuth2UserService)
                        )
                        .successHandler(successHandler)
                )
                .logout(logout -> logout.permitAll())
                .csrf(csrf -> csrf.disable()); // 개발 중에는 비활성화 가능

        return http.build();
    }
//        @Bean
//         public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
//                 return config.getAuthenticationManager();
//     }
}

