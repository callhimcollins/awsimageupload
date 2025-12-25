package com.drop.awsimageupload.datastore;

import com.drop.awsimageupload.profile.UserProfile;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Repository
public class FakeUserProfileDataStore {

    private static final List<UserProfile> userProfiles = new ArrayList<UserProfile>();

    static {
        userProfiles.add(new UserProfile(UUID.fromString("848c71d4-4c65-47ce-8090-3bc660db3ad1"), "johnjones", null));
        userProfiles.add(new UserProfile(UUID.fromString("7f2dae88-d6f8-4778-8b55-0bad334e5fdb"), "antonio",  null));
    }

    public List<UserProfile> getUserProfiles() {
        return userProfiles;
    }
}
