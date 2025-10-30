package com.lifenavi.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Spring Securityの設定クラス（開発用）
 *
 * 注意: 本番環境では適切な認証・認可設定が必要
 *
 * @author Claude (Anthropic)
 * @version 1.0
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /**
     * セキュリティフィルターチェーンの設定
     * 開発段階では全てのエンドポイントへのアクセスを許可
     *
     * @param http HttpSecurityオブジェクト
     * @return SecurityFilterChain
     * @throws Exception 設定エラー
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())  // 開発用: CSRF保護を無効化
            .authorizeHttpRequests(auth -> auth
                .anyRequest().permitAll()   // 全てのリクエストを許可
            );
        return http.build();
    }

    /**
     * パスワードエンコーダーのBean定義
     * BCryptアルゴリズムを使用
     *
     * @return PasswordEncoder
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

}
