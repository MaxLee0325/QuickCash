package com.example.csci_3130_iteration1;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import com.example.csci_3130_iteration1.models.UserProfile;

import org.junit.Test;

public class UserProfileUnitTest {
    UserProfile profile = new UserProfile("abc@d.com", "employee", 0, 0, "123");

    @Test
    public void testCorrectUpdateAverageRating() {
        profile.setTotalRatings(200);
        profile.setNumberOfRatings(50);
        profile.updateAverageRating();
        assertEquals(4.0, profile.getAverageRating(), 0.001);
    }

    @Test
    public void testIncorrectUpdateAverageRating() {
        profile.setTotalRatings(200);
        profile.setNumberOfRatings(50);
        profile.updateAverageRating();
        assertNotEquals(5.0, profile.getAverageRating(), 0.001);
    }
}
