package com.investor.fileupload.controller;

import com.investor.fileupload.model.FileMetadata;
import com.investor.fileupload.model.FileStatus;
import com.investor.fileupload.service.FileService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/files")
@CrossOrigin(origins = "*")
public class FileUploadController {

    private final FileService fileService;

    public FileUploadController(FileService fileService) {
        this.fileService = fileService;
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, Object>> uploadFile(
            @RequestParam("file") @NotNull MultipartFile file,
            @RequestParam("investorId") @NotBlank String investorId) {

        try {
            FileMetadata fileMetadata = fileService.uploadFile(file, investorId);

            Map<String, Object> response = Map.of(
                    "id", fileMetadata.getId(),
                    "investorId", fileMetadata.getInvestorId(),
                    "s3Url", fileMetadata.getS3Url(),
                    "status", fileMetadata.getStatus().toString(),
                    "message", "File uploaded successfully");

            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IOException | IllegalArgumentException e) {
            Map<String, Object> errorResponse = Map.of(
                    "error", e.getMessage(),
                    "status", "failed");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    @GetMapping("/investor/{investorId}")
    public ResponseEntity<List<FileMetadata>> getFilesByInvestor(@PathVariable @NotBlank String investorId) {
        try {
            List<FileMetadata> files = fileService.getFilesByInvestor(investorId);
            return ResponseEntity.ok(files);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/{fileId}")
    public ResponseEntity<FileMetadata> getFileById(@PathVariable @NotBlank String fileId) {
        try {
            Optional<FileMetadata> fileMetadata = fileService.getFileById(fileId);
            return fileMetadata.map(ResponseEntity::ok)
                    .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PutMapping("/{fileId}/status")
    public ResponseEntity<Map<String, String>> updateFileStatus(
            @PathVariable @NotBlank String fileId,
            @RequestParam FileStatus status) {

        try {
            fileService.updateFileStatus(fileId, status);
            Map<String, String> response = Map.of(
                    "message", "File status updated successfully",
                    "status", status.toString());
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, String> response = Map.of("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        } catch (Exception e) {
            Map<String, String> response = Map.of("error", "Failed to update status");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

}