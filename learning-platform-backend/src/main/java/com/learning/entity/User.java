package com.learning.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * 用户实体
 * 只用一种角色：STUDENT（学生），简化权限模型
 */
@Entity
@Table(name = "user")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 用户名（学号），唯一 */
    @Column(nullable = false, unique = true, length = 50)
    private String username;

    /** 密码（BCrypt加密存储） */
    @Column(nullable = false, length = 255)
    private String password;

    /** 昵称 */
    @Column(length = 50)
    private String nickname;

    /** 头像URL */
    @Column(length = 500)
    private String avatar;

    /** 手机号（选填） */
    @Column(length = 20)
    private String phone;

    /** 邮箱（选填） */
    @Column(length = 100)
    private String email;

    /** 角色：固定 STUDENT */
    @Column(nullable = false, length = 20)
    private String role = "STUDENT";

    /** 是否启用 */
    @Column(nullable = false)
    private Boolean enabled = true;

    /** 注册时间 */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /** 更新时间 */
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // ==================== 自动填充时间 ====================

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // ==================== Getter/Setter ====================

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }
    public String getAvatar() { return avatar; }
    public void setAvatar(String avatar) { this.avatar = avatar; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public Boolean getEnabled() { return enabled; }
    public void setEnabled(Boolean enabled) { this.enabled = enabled; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
