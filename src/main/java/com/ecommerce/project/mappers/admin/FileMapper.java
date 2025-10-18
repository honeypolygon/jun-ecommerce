package com.ecommerce.project.mappers.admin;

import org.apache.ibatis.annotations.Mapper;

import com.ecommerce.project.dto.AttachFileDTO;

@Mapper
public interface FileMapper {

    int insertPopupFile(AttachFileDTO attachFileDTO);  // 파일정보 저장

    String selectOldFilePath(int attachId); // 팝업수정: 팝업 이미지 수정시 이전 파일의 filePath 컬럼 조회(이전파일 삭제용)

    int updatetPopupFile(AttachFileDTO attachFileDTO);  // 팝업 첨부파일 정보 수정

    int deleteAttachFile(int attachId); // 첨부파일 데이터 삭제

}
