package com.kakogawa.traffic.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Enforcement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // 自動連番される識別ID

    @Column(nullable = false)
    private LocalDateTime enforcementDate; // 取り締まりの実施日時

    @Column(nullable = false, length = 255)
    private String location; // 取り締まりの場所

    @Column(columnDefinition = "TEXT")
    private String description; // 文字情報（詳細・内容）

    private String mediaPath; // 画像・動画のファイル保存先パス

    private String posterName; // 💡【追加仕様】投稿者名（未入力可 / 管理者は"管理者"で固定）

    private LocalDateTime createdAt = LocalDateTime.now(); // 投稿受付日時

    // --- ゲッターとセッター（データの読み書き用メソッド） ---

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public LocalDateTime getEnforcementDate() { return enforcementDate; }
    public void setEnforcementDate(LocalDateTime enforcementDate) { this.enforcementDate = enforcementDate; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getMediaPath() { return mediaPath; }
    public void setMediaPath(String mediaPath) { this.mediaPath = mediaPath; }

    public String getPosterName() { return posterName; }
    public void setPosterName(String posterName) { this.posterName = posterName; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
