package com.kakogawa.traffic.config;

import java.nio.file.Paths;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // プロジェクト直下にある「upload」フォルダの絶対パスを取得して指定
        String uploadDir = Paths.get("./upload").toAbsolutePath().toUri().toString();
        // ブラウザから「/upload/ファイル名」でアクセスされた際に、上記の実際のフォルダを見に行くように設定
        registry.addResourceHandler("/upload/**").addResourceLocations(uploadDir);
    }
}
