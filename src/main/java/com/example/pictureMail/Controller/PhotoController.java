package com.example.pictureMail.Controller;

import com.example.pictureMail.Dto.PhotoUploadRequest;
import com.example.pictureMail.Entity.PhotoEntity;
import com.example.pictureMail.Service.PhotoService;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/photos")
public class PhotoController {

    @Autowired
    private PhotoService photoService;

    @PostMapping("/upload")
    public ResponseEntity<?> uploadPhoto(
            @RequestParam("email") String email,
            @RequestParam("file") MultipartFile file
    ) {
        try {
            PhotoUploadRequest request = new PhotoUploadRequest();
            request.setEmail(email);
            request.setFile(file);

            PhotoEntity savedPhoto = photoService.savePhoto(request);
            return ResponseEntity.ok(savedPhoto);
        }  catch (Exception e) {
            e.printStackTrace();
            // 클라이언트에도 메시지 그대로 전달
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body("업로드 실패 원인: " + e.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<List<PhotoEntity>> getAllPhotos() {
        return ResponseEntity.ok(photoService.findAllPhotos());
    }

    @GetMapping("/{id}/image")
    public ResponseEntity<UrlResource> getPhoto(@PathVariable long id) throws IOException {
        PhotoEntity photo = photoService.getPhoto(id);

        Path path = Paths.get(photo.getFilePath());
        UrlResource resource = new UrlResource(path.toUri());

        if(!resource.exists()){
            return ResponseEntity.notFound().build();
        }

        String contentType = Files.probeContentType(path);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType != null ? contentType : "application/octet-stream"))
                .body(resource);
    }
}
