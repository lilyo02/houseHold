package com.bu.controller;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.bu.entity.Expense;
import com.bu.entity.User;
import com.bu.repository.RepoExpense;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpSession;

@Controller
public class MyPageController {

    @Autowired
    private RepoExpense repoExpense;

    @GetMapping("/mypage")
    public String showMyPage(@RequestParam(required = false) Integer year,
                             @RequestParam(required = false) Integer month,
                             HttpSession session, Model m) {

        User user = (User) session.getAttribute("user");
        if (user == null) return "redirect:/login";

        LocalDate today = LocalDate.now();
        int y = (year != null) ? year : today.getYear();
        int mVal = (month != null) ? month : today.getMonthValue();

        // 1. 기간 계산
        LocalDate start = LocalDate.of(y, mVal, 1);
        LocalDate end = start.withDayOfMonth(start.lengthOfMonth());

        // 2. 데이터 조회
        List<Expense> expenses = repoExpense.findByUserAndExpenseDateBetween(user, start, end);

        // 3. 통계 계산
        Map<String, Integer> stats = new HashMap<>();
        List<String> validCategories = List.of("식비", "교통", "의료", "취미", "고정", "기타");

        for (Expense e : expenses) {
            if (!"출금".equals(e.getType())) continue;

            String raw = Optional.ofNullable(e.getCategory()).orElse("").trim();
            String category = (validCategories.contains(raw) && !raw.isEmpty()) ? raw : "기타";

            stats.put(category, stats.getOrDefault(category, 0) + e.getAmount());
        }

        // 4. 모델에 통계 관련 정보 추가
        m.addAttribute("username", user.getUsername());
        m.addAttribute("totalSpending", stats.values().stream().mapToInt(Integer::intValue).sum());
        m.addAttribute("totalDeposit", expenses.stream()
                .filter(e -> "입금".equals(e.getType()))
                .mapToInt(e -> Optional.ofNullable(e.getDeposit()).orElse(0)).sum());

        try {
            String json = new ObjectMapper().writeValueAsString(stats);
            m.addAttribute("categoryStatsJson", json);
        } catch (Exception e) {
            m.addAttribute("categoryStatsJson", "{}");
        }

        // 5. 현재 연도/월 정보 전달
        m.addAttribute("currentYear", y);
        m.addAttribute("currentMonth", mVal);

        // 6. 이전/다음 달 계산 후 전달
        int prevMonth = (mVal == 1) ? 12 : mVal - 1;
        int prevYear = (mVal == 1) ? y - 1 : y;
        int nextMonth = (mVal == 12) ? 1 : mVal + 1;
        int nextYear = (mVal == 12) ? y + 1 : y;

        m.addAttribute("prevYear", prevYear);
        m.addAttribute("prevMonth", prevMonth);
        m.addAttribute("nextYear", nextYear);
        m.addAttribute("nextMonth", nextMonth);

        return "myPage";
    }
}
