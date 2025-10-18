package com.ecommerce.project.controller.admin;

import java.io.ByteArrayOutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.ecommerce.project.dto.SearchDTO;
import com.ecommerce.project.dto.UserDTO;
import com.ecommerce.project.service.admin.AdminService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;




@RequestMapping("/admin")
@Controller
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    @Autowired
    private AdminService adminService;

    @GetMapping("/logout")
    public String adminLogout(HttpSession session) {
        session.invalidate();
        return "index";
    }
    
    @PostMapping("/exceldownload")
    public ResponseEntity<byte[]> exceldouwnload(
        HttpServletResponse res
        , HttpServletRequest req
        , SearchDTO searchDTO) throws Exception {

        String excelName = req.getParameter("excelName");   // 엑셀 파일 이름
        String excelTitle = ""; // 엑셀 title
        String thString = req.getParameter("header"); // th 값이  , 로 연결된 String으로 들어옴
        String[] thSplitData = thString.split(","); // String 배열에 , 로 split해서 저장 ===> 엑셀 데이터 항목 및 cell 갯수 뽑을 때 사용

        List<HashMap<String,Object>> list = new ArrayList<>(); // 리스트 받아올 객체 생성

        // 엑셀 시트 생성
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Sheet1"); // 엑셀 sheet 이름

        // title font style
        Font titleFont = workbook.createFont();
        titleFont.setFontName("맑은 고딕"); // 없는 폰트의 경우 셀자동너비 옵션이 동작하지 않을 수 있음. 폰트세팅 추천함
        titleFont.setBold(true);
        titleFont.setFontHeight((short) 280);  // 폰트 크기 : 14

        CellStyle excel_title_style = workbook.createCellStyle();
        excel_title_style.setAlignment(HorizontalAlignment.CENTER);
        excel_title_style.setVerticalAlignment(VerticalAlignment.CENTER);
        excel_title_style.setBorderLeft(BorderStyle.THIN);
        excel_title_style.setBorderTop(BorderStyle.THIN);
        excel_title_style.setBorderRight(BorderStyle.THIN);
        excel_title_style.setBorderBottom(BorderStyle.THIN);
        excel_title_style.setFont(titleFont);


        // header font style
        Font headerFont = workbook.createFont();
        headerFont.setFontName("맑은 고딕");
        headerFont.setBold(true);
        headerFont.setFontHeight((short) 200);  // 폰트 크기 : 10
        
        CellStyle table_header_style = workbook.createCellStyle();
        table_header_style.setAlignment(HorizontalAlignment.CENTER);
        table_header_style.setVerticalAlignment(VerticalAlignment.CENTER);
        table_header_style.setFillForegroundColor(IndexedColors.YELLOW.getIndex());
        table_header_style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        table_header_style.setBorderLeft(BorderStyle.THIN);
        table_header_style.setBorderTop(BorderStyle.THIN);
        table_header_style.setBorderRight(BorderStyle.THIN);
        table_header_style.setBorderBottom(BorderStyle.THIN);
        table_header_style.setFont(headerFont);


        // data font style
        Font dataFont = workbook.createFont();
        dataFont.setFontName("맑은 고딕");
        dataFont.setFontHeight((short) 200);  // 폰트 크기 : 10
        
        CellStyle table_data_style = workbook.createCellStyle();
        table_data_style.setAlignment(HorizontalAlignment.CENTER);
        table_data_style.setVerticalAlignment(VerticalAlignment.CENTER);
        table_data_style.setBorderLeft(BorderStyle.THIN);
        table_data_style.setBorderTop(BorderStyle.THIN);
        table_data_style.setBorderRight(BorderStyle.THIN);
        table_data_style.setBorderBottom(BorderStyle.THIN);
        table_data_style.setFont(dataFont);
        
        // header
        Row headerRow1 = sheet.createRow(0);
        Cell headerCell = null;
        headerRow1.setHeight((short) 500);  // row 높이 : 25

System.out.println(excelName + "   excelName");

        // 엑셀 title 세팅
        if(excelName.equals("userInfoList")) {
            excelTitle = "회원관리 리스트";
            list = adminService.excelDownloadUserInfoList(searchDTO);   // 회원관리
            // 엑셀 header 셀 병합
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 9));
        } else if(excelName.equals("loginHistoryList")) {
            excelTitle = "로그인이력 리스트";
            list = adminService.excelDownloadLoginHistoryList(searchDTO);  // 로그인 이력관리
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 5));
        } else if(excelName.equals("menuAccessList")) {
            excelTitle = "메뉴접근이력 리스트";
            list = adminService.excelDownloadMenuAccessList(searchDTO);  // 메뉴접근이력관리
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 9));
        }

        for(int i=0; i<thSplitData.length; i++) { // th 항목 갯수대로 title cell을 만듬 => 병합하기위함
            headerCell = headerRow1.createCell(i);
            headerCell.setCellValue(excelTitle);
            headerCell.setCellStyle(excel_title_style);
        }
        
        Row titleRow = sheet.createRow(1);
        Cell titleCell = null;

        for(int i=0; i<thSplitData.length; i++) {
            titleCell = titleRow.createCell(i);
            titleCell.setCellValue(thSplitData[i]); titleCell.setCellStyle(table_header_style);
        }

        // 0은 excel title, 1은 데이터 항목(th), 데이터 row는 2부터 시작
        int rowcount = 2;
        
        // 데이터 세팅
        for(int i=0; i<list.size(); i++) {
            Row dataRow = sheet.createRow(rowcount++);
            
            for(int j=0; j<list.get(i).size(); j ++) {

                if(excelName.equals("userInfoList")) {  //  회원관리 리스트
                    Cell dataCell = dataRow.createCell(j++);
                    dataCell.setCellValue(list.get(i).get("rnum").toString()); dataCell.setCellStyle(table_data_style); sheet.autoSizeColumn(0);
                    dataCell = dataRow.createCell(j++);
                    dataCell.setCellValue(list.get(i).get("userName").toString()); dataCell.setCellStyle(table_data_style); sheet.autoSizeColumn(1);
                    dataCell = dataRow.createCell(j++);
                    dataCell.setCellValue(list.get(i).get("userId").toString()); dataCell.setCellStyle(table_data_style); sheet.autoSizeColumn(2);
                    dataCell = dataRow.createCell(j++);
                    dataCell.setCellValue(list.get(i).get("userEmail").toString()); dataCell.setCellStyle(table_data_style); sheet.autoSizeColumn(3);
                    dataCell = dataRow.createCell(j++);
                    dataCell.setCellValue(list.get(i).get("userBirth").toString()); dataCell.setCellStyle(table_data_style); sheet.autoSizeColumn(4);
                    dataCell = dataRow.createCell(j++);
                    dataCell.setCellValue("기본배송지" + i); dataCell.setCellStyle(table_data_style); sheet.autoSizeColumn(5);      // TO-DO : 주소 데이터로 수정
                    dataCell = dataRow.createCell(j++);
                    dataCell.setCellValue(list.get(i).get("userTel").toString()); dataCell.setCellStyle(table_data_style); sheet.autoSizeColumn(6);
                    dataCell = dataRow.createCell(j++);
                    dataCell.setCellValue(list.get(i).get("userYn").toString()); dataCell.setCellStyle(table_data_style); sheet.autoSizeColumn(7);
                    dataCell = dataRow.createCell(j++);
                    dataCell.setCellValue(list.get(i).get("userRole").toString()); dataCell.setCellStyle(table_data_style); sheet.autoSizeColumn(8);
                    dataCell = dataRow.createCell(j);
                    dataCell.setCellValue(list.get(i).get("loginDtm").toString()); dataCell.setCellStyle(table_data_style); sheet.autoSizeColumn(9);

                } else if(excelName.equals("loginHistoryList")) {   // 로그인이력 리스트

                    Cell dataCell = dataRow.createCell(j++);
                    dataCell.setCellValue(list.get(i).get("rnum").toString()); dataCell.setCellStyle(table_data_style); sheet.autoSizeColumn(0);
                    dataCell = dataRow.createCell(j++);
                    dataCell.setCellValue(list.get(i).get("userId").toString()); dataCell.setCellStyle(table_data_style); sheet.autoSizeColumn(1);
                    dataCell = dataRow.createCell(j++);
                    dataCell.setCellValue(list.get(i).get("userName").toString()); dataCell.setCellStyle(table_data_style); sheet.autoSizeColumn(2);
                    dataCell = dataRow.createCell(j++);
                    dataCell.setCellValue(list.get(i).get("loginBrowser").toString()); dataCell.setCellStyle(table_data_style); sheet.autoSizeColumn(3);
                    dataCell = dataRow.createCell(j++);
                    dataCell.setCellValue(list.get(i).get("loginIp").toString()); dataCell.setCellStyle(table_data_style); sheet.autoSizeColumn(4);
                    dataCell = dataRow.createCell(j++);
                    dataCell.setCellValue(list.get(i).get("loginDtm").toString()); dataCell.setCellStyle(table_data_style); sheet.autoSizeColumn(5);
                    
                } else if(excelName.equals("menuAccessList")) {     // 메뉴접근이력 리스트

                    Cell dataCell = dataRow.createCell(j++);
                    dataCell.setCellValue(list.get(i).get("rnum").toString()); dataCell.setCellStyle(table_data_style); sheet.autoSizeColumn(0);
                    dataCell = dataRow.createCell(j++);
                    dataCell.setCellValue(list.get(i).get("userId").toString()); dataCell.setCellStyle(table_data_style); sheet.autoSizeColumn(1);
                    dataCell = dataRow.createCell(j++);
                    dataCell.setCellValue(list.get(i).get("userName").toString()); dataCell.setCellStyle(table_data_style); sheet.autoSizeColumn(2);
                    dataCell = dataRow.createCell(j++);
                    dataCell.setCellValue(list.get(i).get("mapUrl").toString()); dataCell.setCellStyle(table_data_style); sheet.autoSizeColumn(3);
                    dataCell = dataRow.createCell(j++);
                    dataCell.setCellValue(list.get(i).get("sourceUrl").toString()); dataCell.setCellStyle(table_data_style); sheet.autoSizeColumn(4);
                    dataCell = dataRow.createCell(j++);
                    dataCell.setCellValue(list.get(i).get("menuName").toString()); dataCell.setCellStyle(table_data_style); sheet.autoSizeColumn(5);
                    dataCell = dataRow.createCell(j++);
                    dataCell.setCellValue(list.get(i).get("useRole").toString()); dataCell.setCellStyle(table_data_style); sheet.autoSizeColumn(6);
                    dataCell = dataRow.createCell(j++);
                    dataCell.setCellValue(list.get(i).get("accessIp").toString()); dataCell.setCellStyle(table_data_style); sheet.autoSizeColumn(7);
                    dataCell = dataRow.createCell(j++);
                    dataCell.setCellValue(list.get(i).get("accessBrowser").toString()); dataCell.setCellStyle(table_data_style); sheet.autoSizeColumn(8);
                    dataCell = dataRow.createCell(j++);
                    dataCell.setCellValue(list.get(i).get("accessDtm").toString()); dataCell.setCellStyle(table_data_style); sheet.autoSizeColumn(9);
                }

            }
        }

        // 엑셀파일을 ByteArrayOutputStream에 저장
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);
        workbook.close();

        // 파일 이름 + 밀리세컨드 => 파일명 중복방지, 다운로드 캐싱방지
        excelName = excelName + "_" + System.currentTimeMillis();

        // HTTP 응답 헤더에 저장
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "attchment; filename=" + excelName + ".xlsx");
        headers.add("Content-Type", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

        return new ResponseEntity<>(outputStream.toByteArray(), headers, HttpStatus.OK);
    }

    // 메뉴 집입시 메뉴 접근 이력 저장
    public void insertAccessMenuInfo(String menuUrl, HttpServletRequest request) {
        // 아이피 저장
        String ip = findUserIp(request);

        // 접속 브라우저 저장
        String browser 	 = "";
        String userAgent = request.getHeader("User-Agent");		
            
        if(userAgent.indexOf("Trident") > -1) {												// IE
            browser = "ie";
        } else if(userAgent.indexOf("Edge") > -1) {											// Edge
            browser = "edge";
        } else if(userAgent.indexOf("Whale") > -1) { 										// Naver Whale
            browser = "whale";
        } else if(userAgent.indexOf("Opera") > -1 || userAgent.indexOf("OPR") > -1) { 		// Opera
            browser = "opera";
        } else if(userAgent.indexOf("Firefox") > -1) { 										 // Firefox
            browser = "firefox";
        } else if(userAgent.indexOf("Safari") > -1 && userAgent.indexOf("Chrome") == -1 ) {	 // Safari
            browser = "safari";		
        } else if(userAgent.indexOf("Chrome") > -1) {										 // Chrome	
            browser = "chrome";
        }

        int userId = findUserId(request);
        
        if(userId > 0) {
            int menuId = adminService.selectMenuIdInfo(menuUrl);
            
            adminService.insertAccessMenuInfo(userId, menuId, ip, browser);
        }
    }

    public SearchDTO setToday(SearchDTO searchDTO) {

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Calendar cal = Calendar.getInstance();
        String today = sdf.format(cal.getTime());

        if(searchDTO.getSearchStartDate() == null || searchDTO.getSearchStartDate().equals("")) {
            searchDTO.setSearchStartDate(today);
        }
        if(searchDTO.getSearchEndDate() == null || searchDTO.getSearchEndDate().equals("")) {
            searchDTO.setSearchEndDate(today);
        }

        return searchDTO;
    }

    public String findUserIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");

        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-RealIP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("REMOTE_ADDR");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }

        return ip;
    }

    public int findUserId(HttpServletRequest request) {
        HttpSession session = request.getSession();
        UserDTO userDTO = new UserDTO();

        userDTO = (UserDTO) session.getAttribute("loginUser");
        int userId = 0;

        userId = (userDTO != null) ? userDTO.getId() : 0;

        return userId;
    }
}
