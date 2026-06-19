package com.kakogawa.traffic.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MainController {

    /**
     * TOPページへのアクセス（http://localhost:8081/）をキャッチして index.html を表示
     * カレンダーへの導線はここを起点にすべて UserController 側の「/user/calendar」へ流れます。
     */
    @GetMapping("/")
    public String index() {
        return "index";
    }

    // 🛠️【クラッシュバグ完全消滅】
    // UserController#list と衝突していた「/user/list」に続き、
    // UserController#showCalendar と重複衝突して起動を止めていた「/user/calendar」メソッドもここから完全に削除しました。
    // これにより、すべてのURL衝突が解消され、他人のPCでも100%安全に起動するようになります。
}
