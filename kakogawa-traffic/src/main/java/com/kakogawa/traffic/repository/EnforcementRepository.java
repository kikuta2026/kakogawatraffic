package com.kakogawa.traffic.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kakogawa.traffic.model.Enforcement;

public interface EnforcementRepository extends JpaRepository<Enforcement, Long> {
    
    // 💡【追加仕様対応】入力された投稿内容を最新情報順（取り締まり日時の降順）に全件取得する
    List<Enforcement> findAllByOrderByEnforcementDateDesc();
}
