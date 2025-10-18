package com.ecommerce.project.controller;

import java.security.Principal;
import java.util.HashMap;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.ecommerce.project.dto.UserDTO;
import com.ecommerce.project.dto.UserNewPasswordDTO;
import com.ecommerce.project.dto.UserUpdateDTO;
import com.ecommerce.project.service.UserService;

import jakarta.servlet.http.HttpSession;


@Controller
public class UserController {

    @Autowired
    private UserService userService;

    // 회원가입 아이디 중복 확인
    @PostMapping("/user/userId")
    @ResponseBody
    public Map<String, Boolean> checkUserId(@RequestBody Map<String, String> request) {
        String userId = request.get("userId");
        boolean available = userService.isUserIdAvailable(userId);
        Map<String, Boolean> result = new HashMap<>();
        result.put("available", available);
        return result;
    }

    // //카카오 회원가입
    // @GetMapping("/user/kakao/callback")
    // public String kakaoCallback(@RequestParam String code ,HttpSession session) {
    //     //카카오 api에 코드를 보내서 토큰 받음
    //    String accessToken = kakaoService.getAccessToken(code);

    //    //토큰으로 사용자정보 조회
    //    KakaoUserInfo userInfo = kakaoSevice.getUserInfo(accessToken);

    //    //DB에 해당이메일 유저가 있는 지 체크
    //    UserDTO user = userService.findByEmail(userInfo.getEmail());

    //    if(user == null){
    //     session.setAttribute("kakaoUser", userInfo);
    //     return "redirect:/user/kakao/registerFirst";
    //    }
    // }
    
    // 회원가입 약관동의 임시 저장후 개인정보 입력 페이지로 이동
    @PostMapping("/user/register/registerFirst")
    public String saveAgreementToSession(
        @RequestParam(value = "privacyYn", required = false) String privacyYn,
        @RequestParam(value = "receiveYn", required = false) String receiveYn,
        @RequestParam(value = "kakaoEmail", required = false) String kakaoEmail,
        @RequestParam(value = "nickname", required = false) String nickname,
        @RequestParam(value = "address", required = false) String address,
        @RequestParam(value = "userTel", required = false) String userTel,
        @RequestParam(value = "loginType", required = false) String loginType,
        HttpSession session) {
            // 체크 안 했을 경우 기본값 N으로 처리
            if (privacyYn == null) privacyYn = "N";
            if (receiveYn == null) receiveYn = "N";
            // 저장

            loginType = (loginType.equals("KAKAO")) ? "KAKAO" : "GENERAL";
            
            session.setAttribute("privacyYn", privacyYn);
            session.setAttribute("receiveYn", receiveYn);
            session.setAttribute("kakaoEmail", kakaoEmail);
            session.setAttribute("nickname", nickname);
            session.setAttribute("loginType", loginType);

            System.out.println("@@@@@@@@@@@@@@@@@@@"+kakaoEmail);
            // 이동
            return "redirect:/user/register/registerSecond";
        }

    // 회원가입 처리후 최종 페이지로 이동
    @PostMapping("/user/register/registerThird")
    public String processUserRegistration(
        @ModelAttribute UserDTO user, HttpSession session) {
            // 세션에서 privacyYn, receiveYn 꺼내서 user 객체에 넣기
            String email = (String) session.getAttribute("kakaoEmail");
            String privacyYn = (String) session.getAttribute("privacyYn");
            String receiveYn = (String) session.getAttribute("receiveYn");
            user.setPrivacyYn(privacyYn != null ? privacyYn : "N");
            user.setReceiveYn(receiveYn != null ? receiveYn : "N");
            String loginType = (String) session.getAttribute("loginType");
        

            // 실제 DB 저장
            if(email != null && !email.isEmpty()){
                user.setUserEmail(email);
            }
            if(loginType.equals("KAKAO")) {
                user.setLoginType("KAKAO");
                userService.registerKakaoUser(user);
            } else {
                userService.registerUser(user);
            }
            // 세션에 사용자 이름과 아이디 저장
            session.setAttribute("userName", user.getUserName());
            session.setAttribute("userId", user.getUserId());
            // 3단계 완료 화면으로 이동
            return "/user/register/registerThird";
        }

    // // 접근 제어 - 회원가입 개인정보입력 페이지
    // @GetMapping("/user/register/registerSecond")
    // public String showRegisterSecond(HttpSession session, Model model) {
    //     String privacyYn = (String) session.getAttribute("privacyYn");
    //     if (privacyYn == null || !privacyYn.equals("Y")) {
    //         return "redirect:/user/register/registerFirst";
    //     }

    //     String kakaoEmail = (String) session.getAttribute("kakaoEmail");
    //     String kakaoEmail1 = kakaoEmail.split("@")[0];
    //     String kakaoEmail2 = kakaoEmail.split("@")[1];
    //     String nickname = (String) session.getAttribute("nickname");

    //     Map<String, Object> kakaoInfo = new HashMap<>();
    //     kakaoInfo.put("kakaoEmail1", kakaoEmail1);
    //     kakaoInfo.put("kakaoEmail2", kakaoEmail2);
    //     kakaoInfo.put("nickname", nickname);

    //     model.addAttribute("kakaoInfo", kakaoInfo);
    //     return "/user/register/registerSecond";
    // }

    // 접근 제어 - 회원가입 개인정보입력 페이지 (로그인 화면으로 넘어가는 오류?발생으로 임시 수정함)
    @GetMapping("/user/register/registerSecond")
    public String showRegisterSecond(HttpSession session, Model model) {
        String privacyYn = (String) session.getAttribute("privacyYn");
        if (privacyYn == null || !privacyYn.equals("Y")) {
            return "redirect:/user/register/registerFirst";
        }
        String loginType = (String)session.getAttribute("loginType");
        String kakaoEmail = (String) session.getAttribute("kakaoEmail");
        String nickname = (String) session.getAttribute("nickname");

        if(kakaoEmail != null && !kakaoEmail.equals("")){
            System.out.println(loginType);
            Map<String, Object> kakaoInfo = new HashMap<>();
            kakaoInfo.put("kakaoEmail", kakaoEmail);
            kakaoInfo.put("nickname", nickname);

            model.addAttribute("kakaoInfo", kakaoInfo);
        }
            model.addAttribute("loginType", loginType);
    
        return "/user/register/registerSecond";
    }
    
    // 접근 제어 - 회원가입 완료 페이지
    @GetMapping("/user/register/registerThird")
    public String showRegisterThird(HttpSession session) {
        if (session.getAttribute("userId") == null || session.getAttribute("userName") == null) {
            return "redirect:/user/register/registerFirst";
        }
        return "/user/register/registerThird";
    }

    // 개인정보수정 전 본인 확인
    @PostMapping("/user/auth-check") //user_rectify.js 경로(본인확인용) - UserDTO
    @ResponseBody
    public ResponseEntity<?> checkUserAuth(@RequestBody UserDTO input, HttpSession session) {
        // 세션에서 로그인한 사용자 정보 확인
        UserDTO loginUser = (UserDTO) session.getAttribute("loginUser");

        if (loginUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인이 필요합니다.");
        }
        // 로그인한 유저 ID와 입력한 ID 일치 여부 확인
        if (!input.getUserId().equals(loginUser.getUserId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("로그인한 사용자와 입력한 아이디가 일치하지 않습니다.");
        }
        // 실제 비밀번호 비교 (실제 서비스에서는 암호화 비교해야 함)
        UserDTO userFromDb = userService.findByUserIdInfo(input.getUserId());
        if (userFromDb == null || !input.getUserPass().equals(userFromDb.getUserPass())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("아이디 또는 비밀번호가 일치하지 않습니다.");
        }
        // 성공 시 사용자 정보 반환
        return ResponseEntity.ok(userFromDb);
    }

    // 개인정보수정 후 저장
    @PostMapping("/user/update") //user_rectify.js 경로(정보수정용) - UserUpdateDTO
    public ResponseEntity<?> updateUserInfo(@RequestBody UserUpdateDTO dto) {
        boolean success = userService.updateUser(dto);
        if (success) {
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("업데이트 실패");
        }
    }

    // 비밀번호 변경
    @PostMapping("/user/change-password")
    public ResponseEntity<?> changePassword(@RequestBody UserNewPasswordDTO dto, Principal principal) {
        // principal 이 null 이면 로그인 안된 상태
        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인이 필요합니다.");
        }
        String userId = principal.getName(); // 로그인된 사용자의 ID
        boolean result = userService.changePassword(userId, dto.getCurrentPass(), dto.getUserPass());
        if (!result) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("비밀번호 불일치 또는 사용자 없음");
        }
        return ResponseEntity.ok().build();
    }
    
    // 회원탈퇴(사유포함)
    @PostMapping("/user/withdraw")
    @ResponseBody
    public ResponseEntity<?> withdrawUser(@RequestBody Map<String, String> request, HttpSession session) {
        UserDTO loginUser = (UserDTO) session.getAttribute("loginUser");
        if (loginUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인이 필요합니다.");
        }
        String reason = request.get("reason");
        String feedback = request.get("feedback");
        userService.saveWithdrawalInfo(loginUser.getUserId(), reason, feedback); // 탈퇴 정보 저장
        userService.deleteUser(loginUser.getUserId()); // 사용자 탈퇴 처리
        session.invalidate(); // 세션 무효화
        return ResponseEntity.ok("탈퇴 완료");
    }

    // 접근 제어 - 로그인 안 한 경우 마이페이지
    @GetMapping("/user/mypage/firstMypage")
    public String firstMyPage(HttpSession session) {
        UserDTO loginUser = (UserDTO) session.getAttribute("loginUser");
        if (loginUser == null) {
            return "redirect:/user/login";
        }
        return "/user/mypage/firstMypage";
    }

    // 접근 제어 - 로그인 안 한 경우 개인정보수정
    @GetMapping("/user/mypage/rectify")
    public String showUserRectifyPage(HttpSession session) {
        UserDTO loginUser = (UserDTO) session.getAttribute("loginUser");
        if (loginUser == null) {
            return "redirect:/user/login";
        }
        return "user/mypage/rectify";
    }

    // 접근 제어 - 로그인 안 한 경우 비밀번호변경
    @GetMapping("/user/mypage/newPassword")
    public String newPasswordPage(HttpSession session) {
        UserDTO loginUser = (UserDTO) session.getAttribute("loginUser");
        if (loginUser == null) {
            return "redirect:/user/login";
        }
        return "user/mypage/newPassword";
    }

    // 접근 제어 - 로그인 안 한 경우 회원탈퇴 
    @GetMapping("/user/mypage/withdraw")
    public String withdrawPage(HttpSession session) {
        UserDTO loginUser = (UserDTO) session.getAttribute("loginUser");
        if (loginUser == null) {
            return "redirect:/user/login";
        }
        return "/user/mypage/withdraw";
    }

    @GetMapping("/user/login")
    public String loginPage() {
        return "user/login/login";
    }    

    @PostMapping("/user/kakao-login")
    @ResponseBody
    public Map<String,Object>kakaoLogin(@RequestBody Map<String,String> data, HttpSession session) {
        String email = data.get("email");
        String nickname = data.get("nickname");

        Map<String,Object> response = new HashMap<>();

        UserDTO user = userService.findByEmail(email);
        System.out.println("카카오 로그인 유저: " + user);

        if(user != null){

            session.setAttribute("loginUser", user);
            session.setMaxInactiveInterval(3600);
            response.put("status","success");
        } else {
        response.put("status", "signup");
        response.put("redirectUrl", "/user/register/kakao?email=" + email);
        }
         return response;
    }
    
    // @PostMapping("/user/login")
    // public String login(HttpServletRequest request) {
    //     String redirectUrl = (String) request.getSession().getAttribute("redirectUrl");
    //     if (redirectUrl != null) {
    //         return "redirect:" + redirectUrl; // 물품 등록 페이지로 리다이렉트
    //     }
    //     return "redirect:/"; // 기본 홈 페이지로 리다이렉트
    // }

    @GetMapping("/user/logout")
    public String logout(HttpSession session) {
        session.invalidate(); //세션 전체 초기화 
        return "redirect:/";
    }

   @PostMapping("/user/find-id")
   @ResponseBody
   public String findId(@RequestParam("email") String email){
       System.out.println(email);

    String userId = userService.findByUserId(email);
       if(userId == null){
        return "not_found";
       }else{
        return userId;
       }
   }

   @GetMapping("/api/user/me") //작성자 : 류종구(userId 반환 api)
    @ResponseBody
    public Map<String, Object> getCurrentUser(HttpSession session) {
    UserDTO loginUser = (UserDTO) session.getAttribute("loginUser");

    Map<String, Object> response = new HashMap<>();
    if (loginUser == null) {
        response.put("authenticated", false); 
    } else {
        response.put("authenticated", true); 
        response.put("userId", loginUser.getUserId());
        response.put("id",loginUser.getId()); 
        response.put("userName", loginUser.getUserName()); 
        response.put("role", loginUser.getUserRole());
    }

    return response;
}

   //비밀번호 찾기
   @PostMapping("/user/find-pass")
   @ResponseBody
   public Map<String,Object> findPassword(@RequestBody Map<String, String> requestData) {
    String userId = requestData.get("userId");
    String email = requestData.get("email");

    Map<String,Object> response = new HashMap<>();

    if (userId == null || userId.isEmpty() || email == null || email.isEmpty()) {
        response.put("status","error");
        response.put("message","아이디와 이메일을 입력하세요.");
        return response;
    }

    UserDTO user = userService.findByUserPass(userId, email);
    if(user == null){
        response.put("status", "not_found");
        response.put("message", "해당 정보의 회원이 없습니다.");
        return response;
    }
    
    String tempPassword = userService.generateTemporaryPassword();

    //임시비밀번호 암호화
    boolean passwordUpdated = userService.updatePassword(userId,tempPassword);
    

    if(!passwordUpdated){
        response.put("status", "error");
        response.put("message", "비밀번호 업데이트를 실패하였습니다.");
        return response;
    }

    response.put("status", "success");
    response.put("userName", user.getUserName());
    response.put("tempPassword", tempPassword);
    return response;
    
}
}