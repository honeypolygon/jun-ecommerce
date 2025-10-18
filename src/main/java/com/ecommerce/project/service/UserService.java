package com.ecommerce.project.service;


import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.project.dto.LoginHistoryDTO;
import com.ecommerce.project.dto.UserDTO;
import com.ecommerce.project.dto.UserNewPasswordDTO;
import com.ecommerce.project.dto.UserUpdateDTO;
import com.ecommerce.project.mappers.LoginHistoryMapper;
import com.ecommerce.project.mappers.UserMapper;


@Service
public class UserService {
    
    @Autowired
    private UserMapper userMapper;

    @Autowired
    private LoginHistoryMapper loginHistoryMapper;

    private PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    
    public UserDTO selectUserId(UserDTO user) {
        return userMapper.selectUserId(user);
    }
    //로그인
    public UserDTO loginUserInfo(String userId,String userPass){
        
        // UserDTO user = userMapper.loginUserInfo(userId, userPass);
        UserDTO user = userMapper.loginUserInfo(userId);
        // if(user != null && passwordEncoder.matches(userPass, user.getUserPass())){
        //     return user;

        if(user != null) {
            System.out.println("DB에서 가져온 userPass: " + user.getUserPass());
            if (user != null && userPass.equals(user.getUserPass())) {
                return user;
            }
        }
            return null;
    }
    //로그인 저장
    public void saveLoginHistory(LoginHistoryDTO history){
        loginHistoryMapper.insertLoginHistory(history);
    }
    //아이디 찾기
    public String findByUserId(@Param("email") String email) {
        
        return userMapper.findByUserId(email);
    
    }
    //비밀번호 찾기를 통한 회원 정보 확인
    public UserDTO findByUserPass(String userId, String email) {
        return userMapper.findByUserPass(userId, email);
    }
    // 임시비밀번호로 사용자 비밀번호 변경
    public boolean updatePassword(String userId , String tempPassword){
        // String encodedPassword = passwordEncoder.encode(tempPassword); 암호화 주석
        String encodedPassword = tempPassword; 
        return userMapper.updateUserPass(userId, encodedPassword) == 1;
    }
    //임시비밀번호 생성
    public String generateTemporaryPassword(){
        return UUID.randomUUID().toString().substring(0,8);

    }

    // //비밀번호 찾기 (아이디, 이메일로 회원정보 검색)
    // public boolean findByUserPass(String userId, String email) {
    //    UserDTO user = userMapper.findByUserPass(userId ,email);
    //    return user != null;
        
    // }
    //임시비밀번호 발송 및 업데이트
    // public String sendTempPassword(String id, String email) {
    //     UserDTO user = userMapper.findByUserPass(id, email);
    //     if(user == null){
    //         return null;
    //     }
    //     //임시비밀번호 설정
    //     String tempPassword = UUID.randomUUID().toString().substring(0,8);
    //     //비밀번호 암호화
    //     String encodedPassword = passwordEncoder.encode(tempPassword);
    //     //db
    //     int updated = userMapper.updateUserPass(id,encodedPassword);
    //     if(updated > 0){
    //         try{
    //             mailService.sendTempPassword(email, tempPassword);
    //             return tempPassword;
    //         }catch(Exception e){
    //             return null;
    //         }
    //     }else{
    //         return null;
    //     }
    // }
    
    // 회원가입 아이디 중복 확인
    public boolean isUserIdAvailable(String userId) {
        int count = userMapper.countByUserId(userId);
        return count == 0; // 0이면 사용 가능한 아이디
    }
    public List<Map<String, Object>> selectUserPopupList() {
        return userMapper.selectUserPopupList();
    }
    public Map<String, Object> selectUserPopupInfo(int id) {
        return userMapper.selectUserPopupInfo(id);
    }
    public List<Map<String, Object>> selectBannerList() {
        return userMapper.selectBannerList();
    }

    // 회원가입 처리
    // 일반 회원가입 처리
    @Transactional
    public void registerUser(UserDTO user) {
        System.out.println("회원가입 처리: " + user.toString()); 
        user.setLoginType("GENERAL"); // userDTO의 loginType을 'GENERAL'로 설정
        userMapper.insertUser(user); // DB에 저장 -> insertUser는 UserMapper에 정의되어 있어야 함
    }
    //카카오 회원가입 처리
    @Transactional
    public void registerKakaoUser(UserDTO user){
        System.out.println(user.getLoginType());
        userMapper.kakaoInsertUser(user);
    }

    // 개인정보수정 전 본인 확인 (userId로 사용자 정보 조회)
    public UserDTO findByUserIdInfo(String userId) {
        return userMapper.selectUserById(userId);
    }
    // 개인정보수정 전 본인 확인 (입력 비밀번호와 저장된 비밀번호 비교)
    public boolean checkPassword(String rawPassword, String savedPassword) {
        return rawPassword.equals(savedPassword);
    }
    // 개인정보수정 후 저장
    public boolean updateUser(UserUpdateDTO dto) {
        return userMapper.updateUser(dto) == 1;
    }

    // 비밀번호 변경
    @Transactional
    public boolean changePassword(String userId, String currentPass, String userPass) {
        UserDTO user = userMapper.selectUserById(userId);
        if (user == null || !currentPass.equals(user.getUserPass())) {
            return false;
        }
        UserNewPasswordDTO dto = new UserNewPasswordDTO();
        dto.setUserId(userId);
        dto.setUserPass(userPass); 
        return userMapper.updateUserPassword(dto) == 1;
    }

    // 회원탈퇴
    @Transactional
    public boolean deleteUser(String userId) {
        // 실제 삭제 쿼리 실행 (userMapper에 deleteUser 메서드가 있어야 함)
        int deleted = userMapper.deleteUser(userId);
        return deleted == 1;
    }

    // 회원탈퇴 사유
    @Transactional
    public void saveWithdrawalInfo(String userId, String reason, String feedback) {
        userMapper.insertWithdrawal(userId, reason, feedback);
    }

    public UserDTO findByEmail(String email){
          return userMapper.findByEmail(email);
    }
}


