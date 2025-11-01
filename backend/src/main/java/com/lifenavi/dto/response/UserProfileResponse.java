package com.lifenavi.dto.response;

import com.lifenavi.entity.enums.Gender;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * ユーザープロフィールレスポンスDTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserProfileResponse {

    private Long id;
    private String email;
    private String username;
    private Gender gender;
    private LocalDate birthDate;
    private BigDecimal activityLevel;
    private Integer bmr; // 基礎代謝量
}
