package com.investor.fileupload.repository;

import com.investor.fileupload.model.FileMetadata;
import com.investor.fileupload.model.FileStatus;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FileMetadataRepository extends MongoRepository<FileMetadata, String> {

    List<FileMetadata> findByInvestorId(String investorId);

    List<FileMetadata> findByInvestorIdAndStatus(String investorId, FileStatus status);
}