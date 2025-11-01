package com.lifenavi.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * パスワードリセットEntity
 */
@Entity
@Table(name = "password_resets")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PasswordReset {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * ユーザーとの多対1リレーション
     */
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    @NotNull(message = "ユーザーは必須です")
    private User user;

    @NotBlank(message = "一時パスワードハッシュは必須です")
    @Size(max = 255, message = "一時パスワードハッシュは255文字以内です")
    @Column(name = "temp_password_hash", nullable = false, length = 255)
    private String tempPasswordHash;

    /**
     * 管理者ID（将来の拡張用）
     */
    @Column(name = "created_by_admin")
    private Long createdByAdmin;

    @NotNull(message = "有効期限は必須です")
    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    @Column(name = "is_used", nullable = false)
    @Builder.Default
    private Boolean isUsed = false;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * パスワードリセットが有効かどうかを判定
     * @return 有効期限内かつ未使用の場合true
     */
    public boolean isValid() {
        return !isUsed && expiresAt.isAfter(LocalDateTime.now());
    }
}
