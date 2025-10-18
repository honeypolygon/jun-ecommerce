package com.ecommerce.project.mappers;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.ecommerce.project.dto.UserDTO;
import com.ecommerce.project.dto.UserNewPasswordDTO;
import com.ecommerce.project.dto.UserUpdateDTO;

@Mapper
public interface UserMapper {

    UserDTO selectUserId(UserDTO user);
    // UserDTO loginUserInfo(@Param("userId") String userId, @Param("userPass")String userPass);
    UserDTO loginUserInfo(@Param("userId") String userId);
    String findByUserId(@Param("email") String email);
    UserDTO findByUserPass(@Param("userId") String userId, @Param("email") String email);
    int updateUserPass(String userId, String tempPassword);
    String getUserRole(String username);
    UserDTO findByEmail(@Param("email")String email);
    
    // 회원가입 아이디 중복 확인
    int countByUserId(String userId);
    
    // 회원가입 처리
    void insertUser(UserDTO user);
    void kakaoInsertUser(UserDTO user);

    // 개인정보수정 전 본인 확인
    UserDTO selectUserById(String userId);
    // 개인정보수정 후 저장
    int updateUser(UserUpdateDTO dto);

    // 비밀번호 변경
    int updateUserPassword(UserNewPasswordDTO dto);

    // 회원탈퇴
    int deleteUser(String userId);

    // 회원탈퇴 사유
    int insertWithdrawal(
        @Param("userId") String userId, 
        @Param("reason") String reason, 
        @Param("feedback") String feedback);

    List<Map<String, Object>> selectUserPopupList();   // index에 공지팝업 리스트 조회()
    Map<String, Object> selectUserPopupInfo(@Param("id") int id);    // index 공지팝업 데이터 조회 (1 row)
    List<Map<String, Object>> selectBannerList(); //  index 슬라이드 배너 조회

}
