package com.example.pictureMail.Service;

import com.example.pictureMail.Dto.PhotoUploadRequest;
import com.example.pictureMail.Entity.PhotoEntity;
import com.example.pictureMail.Repository.PhotoRepository;

import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PhotoService {
    @Autowired
    private PhotoRepository photoRepository;

    @Autowired
    private MailService mailService;

    @Value("${file.upload-dir}")
    private String uploadURL;

    public PhotoEntity savePhoto(PhotoUploadRequest request) throws IOException, MessagingException {
        MultipartFile file = request.getFile();

        if(file.isEmpty()){
            log.error("❌ 업로드 실패: 파일이 비어 있음");
            throw new IllegalArgumentException("파일이 비어 있습니다.");
        }

        File dir = new File(uploadURL);
        if(!dir.exists()){
            dir.mkdir();
        }

        String filename = System.currentTimeMillis() + "_" + file.getOriginalFilename();
        String filePath = Paths.get(uploadURL, filename).toString();
        file.transferTo(new File(filePath));

        PhotoEntity photo = PhotoEntity.builder()
                .email(request.getEmail())
                .fileName(filename)
                .filePath(filePath)
                .build();

        PhotoEntity saved =  photoRepository.save(photo);

        mailService.sendPhotoMail(
                saved.getEmail(),
                "사진이 도착했습니다 📷",
                "업로드하신 사진을 첨부합니다.",
                saved.getFilePath()
        );

        return saved;
    }

    public List<PhotoEntity> findAllPhotos() {
        return photoRepository.findAll();
    }

    public PhotoEntity getPhoto(Long id) {
        return photoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("사진을 찾을 수 없습니다. id=" + id));
    }
}
