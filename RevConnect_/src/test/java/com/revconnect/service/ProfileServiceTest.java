package com.revconnect.service;

import com.revconnect.dao.ProfileDAO;
import com.revconnect.model.Profile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProfileServiceTest {

    @Mock
    private ProfileDAO mockProfileDAO;

    private ProfileService profileService;

    @BeforeEach
    void setUp() {
        profileService = new ProfileService(mockProfileDAO);
    }

    @Test
    void testCreateProfile_whenProfileDoesNotExist() {

        Profile profile = new Profile();
        profile.setUserId(1);

        when(mockProfileDAO.profileExists(1)).thenReturn(false);
        when(mockProfileDAO.createProfile(profile)).thenReturn(true);

        boolean result = profileService.createOrUpdateProfile(profile);

        assertTrue(result);
        verify(mockProfileDAO).createProfile(profile);
        verify(mockProfileDAO, never()).updateProfile(profile);
    }

    @Test
    void testUpdateProfile_whenProfileExists() {

        Profile profile = new Profile();
        profile.setUserId(1);

        when(mockProfileDAO.profileExists(1)).thenReturn(true);
        when(mockProfileDAO.updateProfile(profile)).thenReturn(true);

        boolean result = profileService.createOrUpdateProfile(profile);

        assertTrue(result);
        verify(mockProfileDAO).updateProfile(profile);
        verify(mockProfileDAO, never()).createProfile(profile);
    }

    @Test
    void testCreateProfile_returnsFalseWhenDAOFails() {

        Profile profile = new Profile();
        profile.setUserId(1);

        when(mockProfileDAO.profileExists(1)).thenReturn(false);
        when(mockProfileDAO.createProfile(profile)).thenReturn(false);

        boolean result = profileService.createOrUpdateProfile(profile);

        assertFalse(result);
    }
}
