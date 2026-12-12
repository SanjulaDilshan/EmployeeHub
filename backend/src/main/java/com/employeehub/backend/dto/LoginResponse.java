package com.employeehub.backend.dto;

public class LoginResponse {

    private Long userId;
    private Long employeeId;
    private String token;
    private String email;
    private String fullName;
    private String role;

    public LoginResponse() {
    }

    public LoginResponse(
            String token,
            String email,
            String fullName,
            String role) {

        this.token = token;
        this.email = email;
        this.fullName = fullName;
        this.role = role;
    }

    public LoginResponse(
            Long userId,
            Long employeeId,
            String token,
            String email,
            String fullName,
            String role) {

        this.userId = userId;
        this.employeeId = employeeId;
        this.token = token;
        this.email = email;
        this.fullName = fullName;
        this.role = role;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
