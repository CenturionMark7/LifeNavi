package com.lifenavi.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * ヘルスチェック用コントローラー
 *
 * @author Claude (Anthropic)
 * @version 1.0
 */
@RestController
@RequestMapping("/api")
public class HealthCheckController {

    /**
     * アプリケーションの稼働状況を確認するエンドポイント
     *
     * @return ステータス情報
     */
    @GetMapping("/health")
    public Map<String, Object> healthCheck() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("application", "LifeNavi");
        response.put("version", "0.0.1-SNAPSHOT");
        return response;
    }

}
