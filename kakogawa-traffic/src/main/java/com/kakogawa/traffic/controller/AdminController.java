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
@RequestMapping("/admin")
public class AdminController {

    private final EnforcementRepository repository;

    public AdminController(EnforcementRepository repository) {
        this.repository = repository;
    }

    // 1. 管理者ログイン画面の表示
    @GetMapping("/login")
    public String login() {
        return "admin/login";
    }

    // 2. 💡【追加仕様】管理者画面メニュー（入力画面へのリンクと編集・削除リストへのリンクを持つトップ）
    @GetMapping("/")
    public String adminIndex() {
        return "admin/index";
    }

    // 3. 💡【追加仕様】管理者による道路情報の入力画面
    @GetMapping("/input")
    public String inputForm(Model model) {
        model.addAttribute("enforcement", new Enforcement());
        return "admin/input";
    }

    // 4. 管理者専用入力の保存処理
    @PostMapping("/input/submit")
    public String submitAdminInput(@ModelAttribute Enforcement enforcement, 
                                   @RequestParam("file") MultipartFile file) throws IOException {
        
        // 💡【追加仕様】管理者が投稿したデータは、名前を必ず「管理者」で固定する
        enforcement.setPosterName("管理者");

        // ファイル保存処理
        handleFileUpload(enforcement, file);

        repository.save(enforcement);
        // 保存後は管理者メニューへ戻る
        return "redirect:/admin/";
    }

    // 5. 💡【仕様変更】編集・削除データの選択リスト（ユーザー投稿・管理者投稿のすべてを表示）
    @GetMapping("/list")
    public String editList(Model model) {
        // すべての投稿データを最新情報順に取得して表示
        model.addAttribute("enforcements", repository.findAllByOrderByEnforcementDateDesc());
        return "admin/list";
    }

    // 6. 編集画面の表示
    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        Enforcement enforcement = repository.findById(id).orElseThrow();
        model.addAttribute("enforcement", enforcement);
        return "admin/edit";
    }

    // 7. データの修正（更新）処理
    @PostMapping("/edit/{id}/update")
    public String updateEnforcement(@PathVariable Long id, 
                                    @ModelAttribute Enforcement enforcement, 
                                    @RequestParam("file") MultipartFile file) throws IOException {
        
        Enforcement existing = repository.findById(id).orElseThrow();
        existing.setEnforcementDate(enforcement.getEnforcementDate());
        existing.setLocation(enforcement.getLocation());
        existing.setDescription(enforcement.getDescription());
        
        // 💡管理者が編集する際、名前項目は上書きせず元の投稿者名（ユーザー名 or 管理者）を維持します
        // もし管理者の名前で上書きしたい場合は、ここで existing.setPosterName("管理者"); に変更も可能です

        handleFileUpload(existing, file);

        repository.save(existing);
        return "redirect:/admin/list";
    }

    // 8. データの削除処理
    @GetMapping("/delete/{id}")
    public String deleteEnforcement(@PathVariable Long id) {
        repository.deleteById(id);
        return "redirect:/admin/list";
    }

    // ファイルアップロードの共通処理
    private void handleFileUpload(Enforcement enforcement, MultipartFile file) throws IOException {
        if (!file.isEmpty()) {
            String fileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
            Path uploadPath = Paths.get("./upload");
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            Files.copy(file.getInputStream(), uploadPath.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
            enforcement.setMediaPath("/upload/" + fileName);
        }
    }
}
