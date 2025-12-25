package com.drop.awsimageupload.filestore;

import com.amazonaws.AmazonServiceException;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.ObjectMetadata;
import com.amazonaws.services.s3.model.S3Object;
import com.amazonaws.services.s3.model.S3ObjectInputStream;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;

@Service
public class FileStore {
    private final AmazonS3 s3;

    @Autowired
    public FileStore(AmazonS3 s3) {
        this.s3 = s3;
    }

    public void save(String bucket,
                     String key,
                     ObjectMetadata metadata,
                     InputStream inputStream
                     ) {
        try {
            s3.putObject(bucket, key, inputStream, metadata);
        } catch (AmazonServiceException e) {
            throw new IllegalStateException("Failed to save file to S3", e);
        }
    }

    public byte[] download(String bucket, String key) {
        try {
            S3Object object = s3.getObject(bucket, key);
            try (S3ObjectInputStream s3is = object.getObjectContent()) {
                return s3is.readAllBytes();
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read file from S3", e);
        } catch (AmazonServiceException e) {
            throw new IllegalStateException("Failed to download file from S3", e);
        }
    }
}
