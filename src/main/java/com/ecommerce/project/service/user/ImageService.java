package com.ecommerce.project.service.user;

import com.ecommerce.project.dto.ImageRegisterDTO;
import com.ecommerce.project.entity.Image;
import com.ecommerce.project.mappers.user.ImageMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ImageService {

    private final ImageMapper imageMapper;

    private final String uploadDir = System.getProperty("user.dir") + "/uploads/";

    /**
     * 이미지파일을 서버에 업로드후 url 받음
     */
    public List<Map<String, String>> uploadFiles(List<MultipartFile> files) throws IOException {
        List<Map<String, String>> imageInfos = new ArrayList<>();

        File directory = new File(uploadDir);
        if (!directory.exists() && !directory.mkdirs()) {
            throw new IOException("업로드디렉터리 작성실패：" + uploadDir);
        }

        for (MultipartFile file : files) {
            if (file.isEmpty()) {
                throw new IOException("수신받은 파일이 없음");
            }

            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null || originalFilename.trim().isEmpty()) {
                throw new IOException("파일명이 무효");
            }

            String uniqueFileName = UUID.randomUUID() + "_" + originalFilename;
            File destinationFile = new File(directory, uniqueFileName);

            file.transferTo(destinationFile);

            String imageUrl = "/uploads/" + uniqueFileName;

            Map<String, String> imageInfo = Map.of(
                    "filename", originalFilename,
                    "imageUrl", imageUrl
            );

            imageInfos.add(imageInfo);
        }

        return imageInfos;
    }



//
//
//    public void registerImage(ImageRegisterDTO dto, Long itemId) {
//        Image image = new Image();
//        image.setItemId(itemId);
//        image.setFilename(dto.getFilename());
//        image.setImageUrl(dto.getImageUrl());
//        image.setSortOrder(dto.getSortOrder());
//        image.setIsMain(dto.getIsMain());
//
//        imageMapper.insertImage(image);
//    }
//
//    public List<Image> getImagesByItemId(Long itemId) {
//        return imageMapper.selectImagesByItemId(itemId);
//    }

    //-- Ryu
    public Image getMainImage(Long itemId) {
            return imageMapper.selectMainImageByItemId(itemId);
        }

}
