package com.kakogawa.traffic.etl;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ScheduledEtlTask {

    private final HyogoPoliceEtlApp etlApp;
    private boolean isFirstExecutionDone = false;

    // 💡 Spring Boot が自動的に実行エンジン（HyogoPoliceEtlApp）をここに注入します
    public ScheduledEtlTask(HyogoPoliceEtlApp etlApp) {
        this.etlApp = etlApp;
    }

    // 🔄【12時間おきの自動定期実行タイマー】
    // fixedRate = 43200000 ミリ秒（＝ちょうど 12 時間）ごとにバックグラウンドで自動作動します。
    // 初回はサーバー起動直後のフライングを防ぐため、12時間周期のタイマーのみで管理します。
    @Scheduled(fixedRate = 43200000, initialDelay = 43200000)
    public void executeAutomaticEtl() {
        System.out.println("[定期タイマー発火] 12時間おきの自動データ同期スケジュールを実行します...");
        runEtlSafely();
    }

    // 🚀【他PC環境でのフライング防止策】
    // Spring Bootが完全に起動し、MySQLとの疎通や初期化が100%完了したイベント（ApplicationReadyEvent）をキャッチします。
    // そこから別スレッドで安全に10秒待機してから最初のETLを実行することで、環境依存の初期化エラーを完全に抹殺します。
    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        if (isFirstExecutionDone) {
            return;
        }
        
        // メインの起動スレッドを絶対に止めないよう、新しいバックグラウンドスレッドで実行
        new Thread(() -> {
            try {
                System.out.println("[起動時タスク] システムの初期化完了を検知しました。安全のため10秒後に最初の自動ETL同期を開始します...");
                Thread.sleep(10000); // 10秒待機
                
                System.out.println("[起動時タスク発火] 初回の自動データ同期を実行します...");
                runEtlSafely();
                isFirstExecutionDone = true;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.err.println("[起動時タスク] 待機中にスレッドが中断されました。");
            }
        }).start();
    }

    /**
     * ETL処理を安全に例外キャッチして実行する共通メソッド
     */
    private void runEtlSafely() {
        try {
            etlApp.runOnce();
        } catch (Exception e) {
            System.err.println("[定期タイマーエラー] ETLの実行中に予期せぬ例外が発生しました。");
            e.printStackTrace();
        }
    }
}
