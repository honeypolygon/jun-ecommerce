package com.ecommerce.project.service.user;

import java.util.List;
import java.util.Map;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import com.ecommerce.project.dto.UserDTO;
import com.ecommerce.project.mappers.UserMapper;
import com.ecommerce.project.service.UserService;

@Service
public class CustomOAuth2UserService implements OAuth2UserService<OAuth2UserRequest, OAuth2User> {

    private final UserService userService;
    private final UserMapper userMapper;

    public CustomOAuth2UserService(UserService userService, UserMapper userMapper) {
        this.userService = userService;
        this.userMapper = userMapper;
    }

    @Override
    public OAuth2User loadUser(OAuth2UserRequest request) throws OAuth2AuthenticationException {
        OAuth2User oauth2User = new DefaultOAuth2UserService().loadUser(request);
        Map<String, Object> attributes = oauth2User.getAttributes();

        // 카카오 계정 정보 파싱
        Map<String, Object> kakaoAccount = (Map<String, Object>) attributes.get("kakao_account");
        Map<String, Object> profile = (Map<String, Object>) kakaoAccount.get("profile");

        String email = (String) kakaoAccount.get("email");
        String nickname = (String) profile.get("nickname");

        // DB에 사용자 존재 여부 확인
        String user = userService.findByUserId(email);
        if (user == null) {
            // 없으면 새로 저장
            UserDTO newUser = new UserDTO();
            newUser.setUserId(email);
            newUser.setUserEmail(email);
            newUser.setUserName(nickname);
            newUser.setLoginType("KAKAO");
            newUser.setUserRole("USER");

            userMapper.kakaoInsertUser(newUser);  // 이미 존재하는 insert문
        }

        // 권한 부여
        List<SimpleGrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_USER"));

        // DefaultOAuth2User 리턴 시, id 키값은 OAuth2SuccessHandler에서 principalKey로 사용됨
        return new DefaultOAuth2User(authorities, attributes, "kakao_account.email");
    }
}