// File: app/src/main/java/com/karinalestari/kehadiran/model/LoginResponse.java
package com.karinalestari.kehadiran.model;

import com.google.gson.annotations.SerializedName;

public class LoginResponse {
    @SerializedName("message")
    private String message;
    @SerializedName("token")
    private String token;
    @SerializedName("user") // Pastikan ini memetakan ke objek User
    private User user;

    public String getMessage() { return message; }
    public String getToken() { return token; }
    public User getUser() { return user; }

    public void setMessage(String message) { this.message = message; }
    public void setToken(String token) { this.token = token; }
    public void setUser(User user) { this.user = user; }
}
