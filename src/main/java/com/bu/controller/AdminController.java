package com.bu.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.bu.entity.Expense;
import com.bu.entity.Inquiry;
import com.bu.entity.User;
import com.bu.repository.RepoExpense;
import com.bu.repository.RepoInquiry;
import com.bu.repository.RepoUser;
import com.bu.service.BalanceService;

import jakarta.servlet.http.HttpSession;

@Controller
public class AdminController {
	
	@Autowired
	private RepoUser repoUser;
	
	@Autowired
	private RepoExpense repoExpense;
	
	@Autowired
	private RepoInquiry repoInquiry;
	
	@Autowired
	private BalanceService balanceService;
	

    @GetMapping("/admin")
    public String adminHome(HttpSession session, Model m) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return "redirect:/login";
        }

        m.addAttribute("username", user.getUsername());
        return "admin/dashboard";
    }
    
    @GetMapping("/admin/users")
    public String showAllUsers(HttpSession session, Model m) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return "redirect:/login";
        }

        List<User> users = repoUser.findAll();
        m.addAttribute("users", users);
        return "admin/users";
    }
    
    @PostMapping("/admin/deleteUser")
    public String deleteUser(@RequestParam Long id, HttpSession session) {
        User admin = (User) session.getAttribute("user");
        if (admin == null || !"ADMIN".equals(admin.getRole())) {
            return "redirect:/login";
        }

        Optional<User> optional = repoUser.findById(id);
        if (optional.isPresent()) {
            User target = optional.get();

            // 1. 지출 내역 삭제
            repoExpense.deleteByUser(target);

            // 2. 문의 내역은 user 필드를 null로 업데이트
            List<Inquiry> inquiries = repoInquiry.findByUser(target);
            for (Inquiry inquiry : inquiries) {
                inquiry.setUser(null);
            }
            repoInquiry.saveAll(inquiries);

            // 3. 사용자 삭제
            repoUser.delete(target);
        }

        return "redirect:/admin/users";
    }



    @GetMapping("/admin/expenses")
    public String showAllExpenses(HttpSession session, Model m) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return "redirect:/login";
        }

        List<Expense> expenses = repoExpense.findAll();
        m.addAttribute("expenses", expenses);
        return "admin/expenses";
    }
    
    @PostMapping("/admin/deleteExpense")
    public String deleteExpense(@RequestParam Long id, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return "redirect:/login";
        }

        repoExpense.deleteById(id);
        return "redirect:/admin/expenses";
    }
    
    @GetMapping("/admin/inquiries")
    public String showInquiries(HttpSession session, Model m) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return "redirect:/login";
        }

        List<Inquiry> inquiries = repoInquiry.findAll();
        m.addAttribute("inquiries", inquiries);
        return "admin/inquiries";
    }

}
