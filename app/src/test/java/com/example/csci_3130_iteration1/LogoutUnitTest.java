package com.example.csci_3130_iteration1;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

public class LogoutUnitTest {

    private SessionManager sessionManager;

    @Before
    public void setUp() {
        // The simulated user is logged in and some sensitive data is saved
        sessionManager = new SessionManager();
        sessionManager.login("sensitive info");
    }

    @Test
    public void testLogoutOptionDisplayed() {
        // The "Logout" option should be displayed when the user is logged in
        assertTrue("Logout option should be displayed when user is logged in", sessionManager.isLogoutOptionVisible());
    }

    @Test
    public void testLogoutActionLogsOutAndClearsSession() {
        // Simulate clicking the Logout button
        sessionManager.logout();

        // The user status should be not logged in
        assertFalse("User should be logged out after clicking Logout", sessionManager.isLoggedIn());

        // Sensitive data should be cleared
        assertFalse("Sensitive user data should be cleared after logout", sessionManager.getUserData() != null);
    }

    @Test
    public void testSecureFeatureAccessAfterLogout() {
        // Simulate clicking the Logout button
        sessionManager.logout();

        // Access to security features is not allowed after logout
        assertFalse("Secure feature should not be accessible after logout", sessionManager.canAccessSecureFeature());
    }

    private static class SessionManager {
        private boolean loggedIn;
        private String userData;

        public SessionManager() {
            loggedIn = false;
            userData = null;
        }

        public void login(String userData) {
            loggedIn = true;
            this.userData = userData;
        }

        public void logout() {
            loggedIn = false;
            userData = null;
        }

        public boolean isLoggedIn() {
            return loggedIn;
        }

        public String getUserData() {
            return userData;
        }

        public boolean isLogoutOptionVisible() {
            return loggedIn;
        }

        public boolean canAccessSecureFeature() {
            return loggedIn;
        }
    }
}
