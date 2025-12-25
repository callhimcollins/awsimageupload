package com.drop.awsimageupload.profile;

import com.amazonaws.services.s3.model.ObjectMetadata;
import com.drop.awsimageupload.buckets.BucketName;
import com.drop.awsimageupload.filestore.FileStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.*;

import static org.apache.http.entity.ContentType.*;

@Service
public class UserProfileService {

    private final UserProfileDataAccessService userProfileDataAccessService;

    private final FileStore fileStore;

    @Autowired
    public UserProfileService(UserProfileDataAccessService userProfileDataAccessService, FileStore fileStore) {
        this.userProfileDataAccessService = userProfileDataAccessService;
        this.fileStore = fileStore;
    }

    List<UserProfile> getUserProfiles() {
        return userProfileDataAccessService.getUserProfiles();
    }

    void uploadUserProfileImage(UUID userProfileId, MultipartFile file) {
        isFileEmpty(file);
        isImage(file);

        // 3. whether the user exists in our database
        UserProfile user = getUserProfileOrThrow(userProfileId);

        // 4. grab some metadata from file if any


        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        ObjectMetadata metadata = new ObjectMetadata();
        metadata.setContentLength(bytes.length);
        metadata.setContentType(file.getContentType());


        // 5. store the image in s3 and update database with s3 image link
        String bucket = BucketName.PROFILE_IMAGE.getBucketName();

        String filename = String.format(
                "%s-%s",
                file.getOriginalFilename(),
                UUID.randomUUID()
        );

        String key = String.format(
                "user-profile/%s/%s",
                user.getUserProfileId(),
                filename
        );

        fileStore.save(
                bucket,
                key,
                metadata,
                new ByteArrayInputStream(bytes)
        );
        user.setUserProfileImageLink(key);

    }

    public byte[] downloadUserProfileImage(UUID userProfileId) {
        UserProfile user = getUserProfileOrThrow(userProfileId);

        // Check if image link exists (handle both null and empty string)
        String imageLink = user.getUserProfileImageLink().orElseThrow(
                () -> new IllegalStateException("User has no profile image link")
        );

        if (imageLink == null || imageLink.isEmpty()) {
            throw new IllegalStateException("User has no profile image");
        }

        String bucket = BucketName.PROFILE_IMAGE.getBucketName();

        System.out.println("Downloading from S3 - Bucket: " + bucket + ", Key: " + imageLink);

        return fileStore.download(bucket, imageLink);
    }

    private static Map<String, String> extractMetaData(MultipartFile file) {
        Map<String, String> metadata = new HashMap<>();
        metadata.put("Content-Type", file.getContentType());
        metadata.put("Content-Length", String.valueOf(file.getSize()));
        return metadata;
    }

    private UserProfile getUserProfileOrThrow(UUID userProfileId) {
        return userProfileDataAccessService
                .getUserProfiles()
                .stream()
                .filter(userProfile -> userProfile.getUserProfileId().equals(userProfileId))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(String.format("User profile %s not found", userProfileId)));
    }

    private static void isImage(MultipartFile file) {
        if (!Arrays.asList(
                IMAGE_JPEG.getMimeType(),
                IMAGE_PNG.getMimeType(),
                IMAGE_GIF.getMimeType()).contains(file.getContentType())) {
            throw new IllegalStateException("File type not supported [" + file.getContentType() + "]");
        }
    }

    private static void isFileEmpty(MultipartFile file) {
        if (file.isEmpty()) {
            throw new IllegalStateException("State is empty");
        }
    }

}
