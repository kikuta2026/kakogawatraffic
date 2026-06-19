package com.kakogawa.traffic.repository;

import java.time.LocalDateTime;
// 🛠️【超重要】Listのエラーを絶対に消滅させるための正しいインポート定義
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.kakogawa.traffic.model.Enforcement;

@Repository
public interface EnforcementRepository extends JpaRepository<Enforcement, Long> {

    // 1. 全データを日付降順（最新順）で取得するメソッド
    List<Enforcement> findAllByOrderByEnforcementDateDesc();

    // 2. カレンダー機能で使用する特定範囲の日付抽出メソッド
    List<Enforcement> findByEnforcementDateBetweenOrderByEnforcementDateAsc(LocalDateTime start, LocalDateTime end);

    // 3. エリア絞り込みメソッド（古い順・昇順）
    List<Enforcement> findByAreaOrderByEnforcementDateAsc(String area);

    // 🛠️【UserControllerの並び替え機能用】エリア絞り込みメソッド（新しい順・降順）
    List<Enforcement> findByAreaOrderByEnforcementDateDesc(String area);

    // 4. カレンダーの特定期間かつ「東播」エリアに絞り込んで抽出する範囲メソッド
    List<Enforcement> findByAreaAndEnforcementDateBetweenOrderByEnforcementDateAsc(String area, LocalDateTime start, LocalDateTime end);

    // 5. 重複判定メソッド
    boolean existsByEnforcementDateAndLocationAndEnforcementType(LocalDateTime date, String location, String type);
}
