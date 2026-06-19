package com.kakogawa.traffic.config;

import java.nio.file.Paths;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {
    
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 💡【PC依存の完全解消】プログラムが動いている場所からの「相対パス」を、自動で絶対URIに変換します
        String uploadDir = Paths.get("./upload").toAbsolutePath().toUri().toString();
        
        // 🛠️【環境依存バグ修正】他人のPC（OSやフォルダ階層の違い）で画像・PDFが404エラーになるのを防ぐガード
        // URI文字列の末尾が「/」で終わっていない場合、Springがディレクトリとして認識せず配下のファイルにアクセスできません。
        if (!uploadDir.endsWith("/")) {
            uploadDir = uploadDir + "/";
        }
        
        System.out.println("[WebMvcConfig] 静的リソースのリレーショナルマッピングURL: " + uploadDir);
        
        // ブラウザから「/upload/ファイル名」および「/uploads/ファイル名」でアクセスされた際に、
        // OSに依存せず、自動解決された上記の実際のフォルダ（末尾スラッシュ完備）を見に行く設定
        registry.addResourceHandler("/upload/**", "/uploads/**")
                .addResourceLocations(uploadDir);
    }
}
