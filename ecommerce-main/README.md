# 📚 웹 애플리케이션 개요
## 1.🌞프로젝트 이름  
#### ✨ Bidly : 실시간 중고 경매 플랫폼 ✨
---
## 2.📌프로젝트 개요  
- 목적 : 중고 물품 거래의 신뢰성과 편의성을 높이기 위해,  
실시간 경매 기반의 온라인 플랫폼을 제공합니다.
- 주요 목표 :
  - 💰 실시간 경매 기능 구현
  - 🔐 로그인 및 회원 인증 시스템
  - 📱 반응형 UI 구현
  - 🧾 입찰 내역 및 낙찰 정보 확인  
  - ⚙️ 관리자 페이지를 통한 사용자 및 상품 관리
---
## 3.🧬기술 스택  
### 🛠 개발 도구  
![VSCode](https://img.shields.io/badge/VSCode-007ACC?style=flat&logo=VisualStudioCode&logoColor=white) ![IntelliJ IDEA](https://img.shields.io/badge/IntelliJ-FF6C37?style=flat&logo=intellijidea&logoColor=white)

### 🎨 프론트엔드  
![HTML5](https://img.shields.io/badge/HTML5-E34F26?style=flat&logo=html5&logoColor=white) ![CSS3](https://img.shields.io/badge/CSS3-1572B6?style=flat&logo=css3&logoColor=white) ![JavaScript](https://img.shields.io/badge/JavaScript-F7DF1E?style=flat&logo=javascript&logoColor=black) ![jQuery](https://img.shields.io/badge/jQuery-0769AD?style=flat&logo=jquery&logoColor=white) ![Bootstrap](https://img.shields.io/badge/Bootstrap-7952B3?style=flat&logo=bootstrap&logoColor=white)

### 🗄 백엔드  
![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?style=flat&logo=springboot&logoColor=white) ![Spring Security](https://img.shields.io/badge/Spring_Security-6DB33F?style=flat&logo=springsecurity&logoColor=white) ![JPA](https://img.shields.io/badge/JPA-59666C?style=flat&logo=hibernate&logoColor=white) ![JSON](https://img.shields.io/badge/JSON-000000?style=flat&logo=json&logoColor=white)

### 💾 데이터베이스  
![MySQL](https://img.shields.io/badge/MySQL-4479A1?style=flat&logo=mysql&logoColor=white) ![AWS RDS](https://img.shields.io/badge/AWS_RDS-527FFF?style=flat&logo=amazonaws&logoColor=white)

### 🤝 협업 및 배포 도구  
![GitHub](https://img.shields.io/badge/GitHub-181717?style=flat&logo=github&logoColor=white) ![Git](https://img.shields.io/badge/Git-F05032?style=flat&logo=git&logoColor=white) ![Figma](https://img.shields.io/badge/Figma-F24E1E?style=flat&logo=figma&logoColor=white) ![Google Sheets](https://img.shields.io/badge/Google_Sheets-34A853?style=flat&logo=googlesheets&logoColor=white) ![AWS](https://img.shields.io/badge/AWS-232F3E?style=flat&logo=amazonaws&logoColor=white) ![Kakao API](https://img.shields.io/badge/Kakao_API-FFCD00?style=flat&logo=kakaotalk&logoColor=black)
### 📋기타 도구
---
## 4.🧑 🤝 🧑참여자 및 역할  
|이름|역할|GitHub|Email|
|-----|-----|-----|-----|
|이정민|팀장| | |
|홍준혁| | | |
|박현주| | | |
|류종구| | | |
|체미루| | | |
|공명천| | | |
---
## 5.⚙️주요 기능 설명  
### 사용자 페이지
- 🔑회원가입 및 로그인
  - 일반 회원가입 및 소셜 로그인 지원 (Kakao)
- 😆마이 페이지
   - 개인정보 수정 및 경매 상품 관리(진행중, 찜목록)
- 👜상품 페이지
   - 상품 목록 및 입찰 페이지
- 🎁상품 등록 페이지
- 📂카테고리 분류
- 🔎검색 기능
### 관리자 페이지
- 📡관리자 페이지 대쉬보드
- 🗃회원 관리
- 🖱상품 등록 및 관리
- 💰입찰 관리
- 🏷배너 관리
---
## 6.🧩아키텍처 다이어그램  

|다이어그램 유형|이미지|
|-----|-----|
|      |  사진  |
|      |  사진  |
|      |  사진  |
---
## 7.🐬DB 설계(MYSQL)
### 관계형 데이터베이스 설계  
 - 데이터 무결성 및 효율성
   - 정규화: 데이터 중복을 최소화하기 위해 테이블을 정규화하여 설계
   - 인덱스 설계: 외래 키 및 자주 조회되는 필드에 인덱스를 설정하여 쿼리 성능 최적화
---
## 8.📊ERD  
|ERD|이미지|
|-----|-----|
|ERD| 사진 |
---
## 9.💻화면 예시  
|화면|이미지|설명|
|-----|-----|-----|
|메인페이지| ![메인페이지](src/main/resources/static/images/capture/Home.png)  |메인 페이지는 사용자가 사이트에 처음 접속했을 때 표시되는 기본 화면입니다.|
|물품 목록 페이지|  ![물품목록페이지](src/main/resources/static/images/capture/데일리경매1.png) |물품 목록과 각 물품의 정보를 확인할 수 있는 페이지입니다.|
|지난 물품 목록 페이지|  ![지난 물품 목록페이지](src/main/resources/static/images/capture/지난경매.png)  |경매가 지난 물품 목록과 각 물품의 정보를 확인할 수 있는 페이지입니다.|
| 물품 디테일 페이지 |  ![물품디테일페이지](src/main/resources/static/images/capture/상품페이지.png) |물품 클릭 시 물품의 상세정보를 보여주고 입찰을 진행할 수 있는 페이지입니다.|
|회원가입 페이지1 |  ![회원가입페이지1](src/main/resources/static/images/capture/회원가입1.png) |회원가입을 할 수 있는 페이지입니다.|
|회원가입 페이지2 |  ![회원가입페이지2](src/main/resources/static/images/capture/회원가입2.png) |회원가입을 할 수 있는 페이지입니다.|
|회원가입 페이지3 |  ![회원가입페이지3](src/main/resources/static/images/capture/회원가입3.png) |회원가입을 할 수 있는 페이지입니다.|
|회원가입 페이지4 |  ![회원가입페이지4](src/main/resources/static/images/capture/회원가입4.png) |회원가입을 할 수 있는 페이지입니다.|
|이메일 인증   |  ![이메일인증](src/main/resources/static/images/capture/이메일인증.jpg) |회원가입 이메일 인증 시 사용자가 받는 이메일입니다.|
|로그인 페이지 |  ![로그인 페이지](src/main/resources/static/images/capture/로그인.png) |회원가입 후 로그인 또는 간편 소셜로그인을 할 수 있는 페이지입니다.|
|물품 등록 페이지1| ![물품 등록 페이지1](src/main/resources/static/images/capture/물품등록1.png) |물품을 등록할 수 있는 페이지입니다.|
|물품 등록 페이지2| ![물품 등록 페이지2](src/main/resources/static/images/capture/물품등록2.png) |물품을 등록할 수 있는 페이지입니다.|
|물품 등록 페이지3| ![물품 등록 페이지3](src/main/resources/static/images/capture/물품등록3.png) |물품을 등록할 수 있는 페이지입니다.|
|마이페이지(홈)|  ![마이페이지-홈](src/main/resources/static/images/capture/마이페이지1(홈).png) |가입한 정보와 입찰 물품에 대한 정보를 확인하고 수정할 수 있는 페이지입니다.|
|마이페이지(정보 수정)|  ![마이페이지-정보수정](src/main/resources/static/images/capture/마이페이지2(개인정보수정).png) |가입한 정보와 입찰 물품에 대한 정보를 확인하고 수정할 수 있는 페이지입니다.|
|마이페이지(비밀번호 변경)|  ![마이페이지-비밀번호 변경](src/main/resources/static/images/capture/마이페이지3(비밀번호변경).png) |가입한 정보와 입찰 물품에 대한 정보를 확인하고 수정할 수 있는 페이지입니다.|
|마이페이지(탈퇴)|  ![마이페이지-탈퇴](src/main/resources/static/images/capture/마이페이지4(탈퇴하기).png) |가입한 정보와 입찰 물품에 대한 정보를 확인하고 수정할 수 있는 페이지입니다.|
|입찰 모달 |  ![입찰 모달](src/main/resources/static/images/capture/입찰모달.JPG) |입찰을 진행할 수 있는 모달창입니다.|
|입찰 기록 모달 |  ![입찰 기록 모달](src/main/resources/static/images/capture/입찰기록모달.JPG) |입찰 기록을 확인할 수 있는 모달창입니다. |
|배송 정보 모달 |  ![배송 정보 모달](src/main/resources/static/images/capture/배송정보모달.JPG) |배송 정보를 확인할 수 있는 모달창입니다. |
|문의하기 모달 |  ![문의하기 모달](src/main/resources/static/images/capture/문의하기모달.jpg) |물품에 관한 문의를 할 수 있는 모달창입니다. |
|커뮤니티 페이지|  ![커뮤니티 페이지](src/main/resources/static/images/capture/커뮤니티.png) |공지사항, 게시판 등을 확인할 수 있는 페이지입니다. |
|고객센터 페이지|  ![고객센터 페이지](src/main/resources/static/images/capture/고객센터.png) |고객센터 페이지입니다. |
|관리자페이지 - 접수대장 |  ![관리자페이지-접수대장](src/main/resources/static/images/capture/관리자-접수대장.png) | 접수대장을 관리할 수 있는 관리자 페이지입니다. |
|관리자페이지 - 입찰현황 |  ![관리자페이지-입찰현황](src/main/resources/static/images/capture/관리자-입찰현황.png) | 입찰현황을 관리할 수 있는 관리자 페이지입니다. |
|관리자페이지 - 낙찰대장|  ![관리자페이지-낙찰대장](src/main/resources/static/images/capture/관리자-낙찰대장.png) | 낙찰대장을 관리할 수 있는 관리자 페이지입니다. |
|관리자페이지 - 회원관리|  ![관리자페이지-회원관리](src/main/resources/static/images/capture/관리자-회원관리.png) | 회원 관리를 할 수 있는 관리자 페이지입니다. |
|관리자페이지 - 메뉴관리|  ![관리자페이지-메뉴관리](src/main/resources/static/images/capture/관리자-메뉴관리.png) | 메뉴 관리를 할 수 있는 관리자 페이지입니다. |
|관리자페이지 - 메뉴관리(메뉴접근이력)|  ![관리자페이지-메뉴접근이력](src/main/resources/static/images/capture/관리자-메뉴접근이력.png)|메뉴접근이력을 관리할 수 있는 관리자 페이지입니다. |
|관리자페이지 - 환경설정(기본설정)|  ![환경설정-기본설정](src/main/resources/static/images/capture/관리자-환경설정(기본설정).png) | 기본 설정을 관리할 수 있는 관리자 페이지입니다. |
|관리자페이지 - 환경설정(배너관리)|  ![환경설정-배너관리](src/main/resources/static/images/capture/관리자-환경설정(배너관리).png) | 배너를 관리할 수 있는 관리자 페이지입니다. |
|관리자페이지 - 환경설정(팝업관리)|  ![환경설정-팝업관리](src/main/resources/static/images/capture/관리자-환경설정(팝업관리).png) | 팝업을 관리할 수 있는 관리자 페이지입니다. |
---
## 10.🔗참고 사이트  
 - [코베이옥션](https://www.kobay.co.kr/kobay/index.do)
---
## 📎부록
---
