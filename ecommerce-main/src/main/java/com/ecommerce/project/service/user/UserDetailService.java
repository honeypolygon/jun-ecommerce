package com.ecommerce.project.service.user;

import java.util.Collections;

import org.springframework.context.annotation.Bean;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.ecommerce.project.dto.UserDTO;
import com.ecommerce.project.mappers.UserMapper;
import com.ecommerce.project.service.UserService;

@Service
public class UserDetailService implements UserDetailsService {

    @Bean
        public AuthenticationManager authenticationManager(
                AuthenticationConfiguration authenticationConfiguration) throws Exception {
            return authenticationConfiguration.getAuthenticationManager();
        }
    private final UserService userService;
    private final UserMapper userMapper;

    public UserDetailService(UserService userService,UserMapper userMapper){
        this.userService = userService;
        this.userMapper = userMapper;
    }

    @Override
    public UserDetails loadUserByUsername(String username){
        UserDTO userDTO = userMapper.loginUserInfo(username);
        
        if(userDTO == null){
            throw new UsernameNotFoundException("회원을 찾을 수 없습니다.");
            
        }
        
        String role = userMapper.getUserRole(username);
        System.out.println(">>> DB에서 불러온 권한: " + role);
        if(role == null){
            throw new UsernameNotFoundException("사용자의 권한을 찾을 수 없습니다.");
        }
        if (!role.startsWith("ROLE_")) {
            role = "ROLE_" + role;
        }
      
        return new User(userDTO.getUserId(),"{noop}"+userDTO.getUserPass(),Collections.singletonList(new SimpleGrantedAuthority(role)));
    }


}
