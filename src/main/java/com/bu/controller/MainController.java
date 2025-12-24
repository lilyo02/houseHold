package com.bu.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.bu.entity.Expense;
import com.bu.entity.User;
import com.bu.repository.RepoExpense;

import jakarta.servlet.http.HttpSession;

@Controller
public class MainController {
	
	@Autowired
	private RepoExpense repoExpense;
	
	@GetMapping("/main")
	public String showMainPage(Model m, HttpSession session) {
		 User loginUser = (User) session.getAttribute("user");
	        if (loginUser == null) {
	            return "redirect:/login";
	        }

	        // 해당 사용자에 대한 가계부 데이터만 조회
	        List<Expense> userExpenses = repoExpense.findByUser(loginUser);
	        m.addAttribute("expenses", userExpenses);

	        return "main";
	}

}
