package com.investor.fileupload.service;

import com.investor.fileupload.model.FileMetadata;
import com.investor.fileupload.model.FileStatus;
import com.investor.fileupload.repository.FileMetadataRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class FileService {

    private final S3Client s3Client;
    private final FileMetadataRepository fileMetadataRepository;

    @Value("${aws.s3.bucket-name}")
    private String bucketName;
    
    @Value("${aws.s3.region}")
    private String region;

    public FileService(S3Client s3Client, FileMetadataRepository fileMetadataRepository) {
        this.s3Client = s3Client;
        this.fileMetadataRepository = fileMetadataRepository;
    }

    public FileMetadata uploadFile(MultipartFile file, String investorId) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File cannot be empty");
        }
        
        if (investorId == null || investorId.trim().isEmpty()) {
            throw new IllegalArgumentException("Investor ID cannot be empty");
        }

        String key = generateS3Key(investorId, file.getOriginalFilename());
        
        try {
            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .contentType(file.getContentType())
                    .contentLength(file.getSize())
                    .build();

            s3Client.putObject(putObjectRequest, RequestBody.fromBytes(file.getBytes()));
            
            String s3Url = generateS3Url(key);
            
            FileMetadata fileMetadata = new FileMetadata(investorId, s3Url);
            return fileMetadataRepository.save(fileMetadata);
            
        } catch (Exception e) {
            throw new IOException("Failed to upload file: " + e.getMessage());
        }
    }

    public List<FileMetadata> getFilesByInvestor(String investorId) {
        return fileMetadataRepository.findByInvestorId(investorId);
    }

    public Optional<FileMetadata> getFileById(String fileId) {
        return fileMetadataRepository.findById(fileId);
    }

    public void updateFileStatus(String fileId, FileStatus status) {
        Optional<FileMetadata> fileMetadata = fileMetadataRepository.findById(fileId);
        if (fileMetadata.isEmpty()) {
            throw new IllegalArgumentException("File not found");
        }
        
        FileMetadata metadata = fileMetadata.get();
        metadata.setStatus(status);
        fileMetadataRepository.save(metadata);
    }

    private String generateS3Key(String investorId, String originalFilename) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String uuid = UUID.randomUUID().toString();
        String sanitizedFilename = sanitizeFilename(originalFilename);
        
        return String.format("investors/%s/%s/%s_%s", investorId, timestamp, uuid, sanitizedFilename);
    }

    private String generateS3Url(String s3Key) {
        return String.format("https://%s.s3.%s.amazonaws.com/%s", bucketName, region, s3Key);
    }

    private String sanitizeFilename(String filename) {
        if (filename == null) {
            return "file";
        }
        return filename.replaceAll("[^a-zA-Z0-9.-]", "_");
    }
}