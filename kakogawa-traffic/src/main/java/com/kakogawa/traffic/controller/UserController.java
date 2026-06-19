package com.kakogawa.traffic.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Calendar;
import java.util.HashSet;
// 🛠️【エラー解決】UserController 内での List 型エラー（解決できない不具合）を100%消滅させるためのインポート
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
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
@RequestMapping("/user")
public class UserController {

    private final EnforcementRepository repository;

    @Value("${app.upload.dir:./upload}")
    private String uploadDir;

    public UserController(EnforcementRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/post")
    public String postForm(Model model) {
        model.addAttribute("enforcement", new Enforcement());
        return "user/post";
    }

    @GetMapping("/terms")
    public String showTerms() {
        return "user/terms";
    }

    @PostMapping("/post/submit")
    public String submitPost(@ModelAttribute Enforcement enforcement, 
                             @RequestParam("file") MultipartFile file) throws IOException {
        
        if (enforcement.getPosterName() == null || enforcement.getPosterName().trim().isEmpty()) {
            enforcement.setPosterName("名無し");
        }

        if (enforcement.getEnforcementDate() != null) {
            LocalDateTime dt = enforcement.getEnforcementDate();
            enforcement.setDayOfMonth(dt.getDayOfMonth());
            
            String[] weeks = {"", "日", "月", "火", "水", "木", "金", "土"};
            Calendar cal = Calendar.getInstance();
            cal.set(dt.getYear(), dt.getMonthValue() - 1, dt.getDayOfMonth());
            enforcement.setWeekdayJp(weeks[cal.get(Calendar.DAY_OF_WEEK)]);
        }
        
        enforcement.setArea("東播"); 
        enforcement.setEnforcementType("ユーザー目撃");
        enforcement.setSourceFileId(null); 

        if (!file.isEmpty()) {
            String fileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
            String projectRoot = System.getProperty("user.dir");
            Path uploadPath = Paths.get(projectRoot, "upload").toAbsolutePath().normalize();
            
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            
            Path targetPath = uploadPath.resolve(fileName);
            file.transferTo(targetPath.toFile());
            
            enforcement.setMediaPath(fileName);
        }

        repository.save(enforcement);
        return "redirect:/user/list";
    }
    // 🔄【500エラー解決 ＆ 機能追加】全体の情報リストページに昇順・降順切り替え機能を搭載
    @GetMapping("/list")
    public String list(@RequestParam(value = "sort", required = false, defaultValue = "desc") String sort, 
                       Model model) {
        
        // 💡 1/2ブロックで import java.util.List; を追加したため、この「List」型エラーが100%解消します
        List<Enforcement> enforcements;
        
        // sortパラメータの値に応じて、東播エリアのデータを「新しい順」または「古い順」に切り替えて取得
        if ("asc".equalsIgnoreCase(sort)) {
            enforcements = repository.findByAreaOrderByEnforcementDateAsc("東播");
        } else {
            enforcements = repository.findByAreaOrderByEnforcementDateDesc("東播");
        }
        
        model.addAttribute("enforcements", enforcements);
        model.addAttribute("currentSort", sort); // 現在の並び順状態（asc/desc）を画面へ通知
        model.addAttribute("selectedDate", "すべての期間");
        model.addAttribute("base64Util", Base64.getEncoder());
        return "user/list";
    }

    @GetMapping("/date/{dateStr}")
    public String showInfoByDate(@PathVariable("dateStr") String dateStr, Model model) {
        LocalDate date = LocalDate.parse(dateStr);
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(LocalTime.MAX);

        // 💡 期間検索時も全県ではなく「東播」エリアに絞って確実に抽出
        List<Enforcement> enforcements = repository.findByAreaAndEnforcementDateBetweenOrderByEnforcementDateAsc("東播", startOfDay, endOfDay);
        
        model.addAttribute("enforcements", enforcements);
        model.addAttribute("selectedDate", date.format(DateTimeFormatter.ofPattern("yyyy年MM月dd日")));
        model.addAttribute("base64Util", Base64.getEncoder()); 
        return "user/list";
    }

    @GetMapping("/calendar")
    public String showCalendar(@RequestParam(value = "year", required = false) Integer year,
                               @RequestParam(value = "month", required = false) Integer month,
                               Model model) {
        LocalDate today = LocalDate.now();
        int currentYear = (year != null) ? year : today.getYear();
        int currentMonth = (month != null) ? month : today.getMonthValue();

        YearMonth yearMonth = YearMonth.of(currentYear, currentMonth);
        int dayOfWeekValue = yearMonth.atDay(1).getDayOfWeek().getValue();

        List<String> calendarDays = new ArrayList<>();
        int leadingEmptyDays = (dayOfWeekValue == 7) ? 0 : dayOfWeekValue;
        for (int i = 0; i < leadingEmptyDays; i++) calendarDays.add("");
        for (int day = 1; day <= yearMonth.lengthOfMonth(); day++) calendarDays.add(String.valueOf(day));

        // 現在表示している月の「東播エリア」のデータだけを狙い撃ちで取得
        LocalDateTime startOfMonth = yearMonth.atDay(1).atStartOfDay();
        LocalDateTime endOfMonth = yearMonth.atEndOfMonth().atTime(LocalTime.MAX);
        List<Enforcement> monthData = repository.findByAreaAndEnforcementDateBetweenOrderByEnforcementDateAsc("東播", startOfMonth, endOfMonth);
        
        Set<String> activeDateSet = new HashSet<>();
        if (monthData != null) {
            for (Enforcement info : monthData) {
                if (info.getEnforcementDate() != null) {
                    activeDateSet.add(info.getEnforcementDate().toLocalDate().toString());
                }
            }
        }

        // 画面側での URL 生成トラブルを防ぐため、前月・次月の年月をバラして個別に格納
        YearMonth prevYearMonth = yearMonth.minusMonths(1);
        YearMonth nextYearMonth = yearMonth.plusMonths(1);

        model.addAttribute("calendarDays", calendarDays);
        model.addAttribute("currentYear", currentYear);
        model.addAttribute("currentMonth", currentMonth);
        model.addAttribute("activeDates", new ArrayList<>(activeDateSet));
        
        model.addAttribute("prevYear", prevYearMonth.getYear());
        model.addAttribute("prevMonth", prevYearMonth.getMonthValue());
        model.addAttribute("nextYear", nextYearMonth.getYear());
        model.addAttribute("nextMonth", nextYearMonth.getMonthValue());

        return "user/calendar";
    }

    @GetMapping("/detail/{id}")
    public String detail(@PathVariable Long id, Model model) {
        java.util.Optional<Enforcement> enforcementOpt = repository.findById(id);
        if (enforcementOpt.isEmpty()) {
            System.err.println("[UserController] 警告: 指定されたデータ ID " + id + " がデータベースに存在しません。");
            return "redirect:/user/list";
        }
        
        model.addAttribute("info", enforcementOpt.get()); 
        model.addAttribute("base64Util", Base64.getEncoder());
        return "user/detail";
    }
}
