package com.revconnect.service;

import com.revconnect.dao.ProfileDAO;
import com.revconnect.model.Profile;

public class ProfileService {

    private ProfileDAO profileDAO = new ProfileDAO();

    public ProfileService() {
    }

    public ProfileService(ProfileDAO profileDAO) {
        this.profileDAO = profileDAO;
    }

    public boolean createOrUpdateProfile(Profile profile) {

        if (profileDAO.profileExists(profile.getUserId())) {
            return profileDAO.updateProfile(profile);
        } else {
            return profileDAO.createProfile(profile);
        }
    }

    public Profile getProfile(int userId) {
        return profileDAO.getProfileByUserId(userId);
    }

    public boolean updateEnhancedProfile(Profile profile) {
        return profileDAO.updateEnhancedProfile(profile);
    }

}
