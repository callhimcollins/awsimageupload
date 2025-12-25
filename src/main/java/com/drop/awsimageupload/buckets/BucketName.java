package com.drop.awsimageupload.buckets;



public enum BucketName {
    PROFILE_IMAGE("aws-image-upload-testing");

    private final String bucketName;
    BucketName(final String bucketName) {
        this.bucketName = bucketName;
    }

    public String getBucketName() {
        return bucketName;
    }

}
