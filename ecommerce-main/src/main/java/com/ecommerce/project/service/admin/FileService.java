package com.ecommerce.project.service.admin;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.UUID;

import javax.imageio.ImageIO;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.ecommerce.project.dto.AttachFileDTO;
import com.ecommerce.project.mappers.admin.FileMapper;

@Service
public class FileService {

    @Autowired
    private FileMapper fileMapper;

    @Value("${file.admin-upload-dir}")
    private String adminUploadDir;
    
    // D:\\ 부터경로잡힘
    String userCom = System.getProperty("user.dir");

    public int saveFileInfo(MultipartFile file, int attachId, String saveCode, String boardCode) {
        
        AttachFileDTO attachFileDTO = new AttachFileDTO();
        int result = 0;

        if(file.isEmpty()) {
            throw new IllegalArgumentException("파일이 비어있습니다.");
        }
        
        try {
            String uploadPath = Paths.get(userCom, adminUploadDir).toString();
            String orginFileName = file.getOriginalFilename();
            String ext = orginFileName.substring(orginFileName.lastIndexOf("."));
            String saveFileName = UUID.randomUUID() + "_" + orginFileName;

            BufferedImage image = ImageIO.read(file.getInputStream());
            int width = image.getWidth();
            int height = image.getHeight();

            // 최종저장 파일 객체생성
            File finalFile = new File(uploadPath, saveFileName);

            if(!finalFile.getParentFile().exists()) {
                finalFile.getParentFile().mkdirs();
            }

            // 파일 저장
            file.transferTo(finalFile);
            
            attachFileDTO.setId(attachId);
            attachFileDTO.setFileName(orginFileName);
            attachFileDTO.setFilePath(adminUploadDir + saveFileName);
            attachFileDTO.setFileSize((int)file.getSize());
            attachFileDTO.setFileWidth(width);
            attachFileDTO.setFileHeight(height);
            attachFileDTO.setFileExt(ext);
            // attachFileDTO.setFileType(file.getContentType());   // => image/JPEG
            attachFileDTO.setFileType(boardCode);

            
            if(saveCode.equals("U")) {  // 팝업, 배너정보 수정일 경우
                String oldFilePath = fileMapper.selectOldFilePath(attachId);
                File oldFile = new File(userCom, oldFilePath);

                if(!oldFilePath.isEmpty() && oldFile.exists()) {
                    oldFile.delete();   // 이전 팝업/배너이미지 삭제
                }
                result = fileMapper.updatetPopupFile(attachFileDTO);
            } else {
                result = fileMapper.insertPopupFile(attachFileDTO);
            }

        } catch (IOException e) {
            throw new RuntimeException("파일저장 실패", e);
        }

        return result;
    }

    public int deleteAttachFile(int attachId) {

        int result = 0;

        String delFilePath = fileMapper.selectOldFilePath(attachId);
        File delFile = new File(userCom, delFilePath);

        if(!delFilePath.isEmpty() && delFile.exists()) {
            delFile.delete();   // 이전 팝업/배너이미지 삭제
        }

        result = fileMapper.deleteAttachFile(attachId);
        return result;
    }

}
