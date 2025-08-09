package com.investor.fileupload;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.mongodb.config.EnableMongoAuditing;

@SpringBootApplication
@EnableMongoAuditing
public class FileUploadApplication {

    private static final Logger logger = LoggerFactory.getLogger(FileUploadApplication.class);

    public static void main(String[] args) {
        logger.info("Starting Investor File Upload API...");
        SpringApplication.run(FileUploadApplication.class, args);
        logger.info("Investor File Upload API started successfully!");
    }
}