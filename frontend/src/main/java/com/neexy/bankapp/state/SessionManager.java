package com.neexy.bankapp.state;

import com.neexy.bankapp.model.AuthResponse;

public class SessionManager {

    private String accessToken;
    private AuthResponse authResponse;

    public void login(AuthResponse authResponse) {
        this.authResponse = authResponse;
        this.accessToken = authResponse.accessToken();
    }

    public void logout() {
        this.authResponse = null;
        this.accessToken = null;
    }

    public boolean isAuthenticated() {
        return accessToken != null && !accessToken.isBlank();
    }

    public String getAccessToken() {
        return accessToken;
    }

    public AuthResponse getAuthResponse() {
        return authResponse;
    }
}
