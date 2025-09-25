package com.example.pictureMail.Dto;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class PhotoUploadRequest {
    private String email;
    private MultipartFile file;
}
