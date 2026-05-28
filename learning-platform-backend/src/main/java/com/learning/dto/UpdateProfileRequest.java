package com.learning.dto;

/**
 * 修改个人信息请求 DTO
 */
public class UpdateProfileRequest {

    private String nickname;
    private String phone;
    private String email;

    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
