package com.investor.fileupload.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.index.Indexed;

@Document(collection = "file_metadata")
public class FileMetadata {
    
    @Id
    private String id;
    
    @Field("investor_id")
    @Indexed
    private String investorId;
    
    @Field("s3_url")
    private String s3Url;
    
    @Field("status")
    private FileStatus status;

    public FileMetadata() {
        this.status = FileStatus.UPLOADED;
    }

    public FileMetadata(String investorId, String s3Url) {
        this();
        this.investorId = investorId;
        this.s3Url = s3Url;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getInvestorId() {
        return investorId;
    }

    public void setInvestorId(String investorId) {
        this.investorId = investorId;
    }

    public String getS3Url() {
        return s3Url;
    }

    public void setS3Url(String s3Url) {
        this.s3Url = s3Url;
    }

    public FileStatus getStatus() {
        return status;
    }

    public void setStatus(FileStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "FileMetadata{" +
                "id='" + id + '\'' +
                ", investorId='" + investorId + '\'' +
                ", s3Url='" + s3Url + '\'' +
                ", status=" + status +
                '}';
    }
}