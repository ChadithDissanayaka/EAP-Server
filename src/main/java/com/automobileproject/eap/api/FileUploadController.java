package com.automobileproject.eap.api;

import com.automobileproject.eap.service.CloudinaryService;
import com.automobileproject.eap.util.StandardResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/upload")
@RequiredArgsConstructor
@Tag(name = "File Upload", description = "Cloudinary image upload endpoints")
public class FileUploadController {

    private final CloudinaryService cloudinaryService;

    @Operation(summary = "Upload an image file to Cloudinary")
    @PostMapping(value = "/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<StandardResponseDTO> uploadImage(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "folder", defaultValue = "autocare/uploads") String folder) throws IOException {

        String imageUrl = cloudinaryService.uploadImage(file, folder);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(StandardResponseDTO.builder()
                        .code(201)
                        .message("Image uploaded successfully")
                        .data(Map.of("url", imageUrl))
                        .build());
    }
}
