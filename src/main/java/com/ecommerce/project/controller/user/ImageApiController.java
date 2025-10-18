package com.ecommerce.project.controller.user;

import com.ecommerce.project.entity.Image;
import com.ecommerce.project.service.user.ImageService;
import com.ecommerce.project.mappers.user.ImageMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/images")
@RequiredArgsConstructor
public class ImageApiController {

    private final ImageService imageService;
    private final ImageMapper imageMapper;

    @PostMapping("/upload")
    public ResponseEntity<Map<String, Object>> uploadImages(@RequestParam("files") List<MultipartFile> files) {
        try {
            List<Map<String, String>> imageInfos = imageService.uploadFiles(files);
            return ResponseEntity.ok(Map.of("images", imageInfos));
        } catch (IOException e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "이미지 업로드 실패"));
        }
    }

       @GetMapping("/item/{itemId}/main")
    public ResponseEntity<Image> getMainImageByItemId(@PathVariable("itemId") Long itemId) {
        Image image = imageMapper.selectMainImageByItemId(itemId);

        if (image != null) {
            return ResponseEntity.ok(image);
        } else {
            return ResponseEntity.notFound().build(); // 대표 이미지 없을 때 404 응답
        }
    }
    @GetMapping("/item/{itemId}/all")
    public List<Image> getAllImagesByItem(@PathVariable("itemId") Long itemId) {
        return imageMapper.selectImagesByItemId(itemId);
    }
}
