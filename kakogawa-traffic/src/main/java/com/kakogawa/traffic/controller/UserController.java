package com.kakogawa.traffic.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.kakogawa.traffic.model.Enforcement;
import com.kakogawa.traffic.repository.EnforcementRepository;

@Controller
@RequestMapping("/user") // 💡ユーザー用画面のURLはすべて「/user/***」から始まります
public class UserController {

    private final EnforcementRepository repository;

    public UserController(EnforcementRepository repository) {
        this.repository = repository;
    }

    // 1. ユーザー投稿画面の表示
    @GetMapping("/post")
    public String postForm(Model model) {
        model.addAttribute("enforcement", new Enforcement());
        return "user/post";
    }

    // 2. ユーザーからの情報投稿（完了ボタン）処理
    @PostMapping("/post/submit")
    public String submitPost(@ModelAttribute Enforcement enforcement, 
                             @RequestParam("file") MultipartFile file) throws IOException {
        
        // 💡【追加仕様】投稿者名が未入力、または空文字の場合は「名無し」に設定する
        if (enforcement.getPosterName() == null || enforcement.getPosterName().trim().isEmpty()) {
            enforcement.setPosterName("名無し");
        }

        // 画像・動画ファイルのアップロード処理
        if (!file.isEmpty()) {
            String fileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
            Path uploadPath = Paths.get("./upload");
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            Files.copy(file.getInputStream(), uploadPath.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
            enforcement.setMediaPath("/upload/" + fileName);
        }

        repository.save(enforcement);
        
        // 投稿完了後は、今回刷新された仕様に従って「最新情報リスト画面」へリダイレクトします
        return "redirect:/user/list";
    }

    // 3. 💡【追加仕様】ユーザー閲覧画面（最新情報順に日付・場所を縦に並べたリスト）
    @GetMapping("/list")
    public String list(Model model) {
        // 取り締まり日時の新しい順に全件取得してリスト画面に渡す
        model.addAttribute("enforcements", repository.findAllByOrderByEnforcementDateDesc());
        return "user/list";
    }

    // 4. 💡【追加仕様】詳細情報画面（リストのリンク先）
    @GetMapping("/detail/{id}")
    public String detail(@PathVariable Long id, Model model) {
        // 選択されたIDに該当する取り締まり情報を1件だけ取得
        Enforcement enforcement = repository.findById(id).orElseThrow();
        model.addAttribute("enforcement", enforcement);
        return "user/detail";
    }
}
