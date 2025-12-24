package com.bu.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.bu.entity.Expense;
import com.bu.entity.User;
import com.bu.repository.RepoExpense;
import com.bu.service.BalanceService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/expenses")
public class ExpenseController {

	@Autowired
	private RepoExpense repoExpense;
	
	@Autowired
	private BalanceService balanceService;
	
	@PostMapping("/expenses")
	public Expense save(@RequestBody Expense expense) {
		return repoExpense.save(expense);
	}
	
	@GetMapping("/expenses")
	public List<Expense> getAll() {
		return repoExpense.findAll();
	}
	
	@GetMapping("/categories")
	public List<String> getCategories() {
	    return List.of("식비", "교통", "카페", "도서", "기타");
	}
	
	@GetMapping("/edit/{id}")
	public String showEditForm(@PathVariable Long id, Model m) {
	    Expense expense = repoExpense.findById(id).orElseThrow();
	    m.addAttribute("expense", expense);
	    return "edit"; // edit.html과 연결
	}

	@PostMapping("/edit/{id}")
	public String saveEditedExpense(@PathVariable Long id, @ModelAttribute Expense form) {
	    Expense expense = repoExpense.findById(id).orElseThrow();

	    expense.setExpenseDate(form.getExpenseDate());
	    expense.setDateTime(form.getDateTime());
	    expense.setStore(form.getStore());
	    expense.setAmount(form.getAmount());
	    expense.setDeposit(form.getDeposit());
	    expense.setCategory(form.getCategory());
	    expense.setMemo(form.getMemo());

	    repoExpense.save(expense);

	    return "redirect:/main";
	}
	
	@Transactional
	@DeleteMapping("/delete/{id}")
	@ResponseBody
	public String deleteExpenseAjax(@PathVariable Long id, HttpSession session) {
	    System.out.println("삭제 요청 도착");
	    User user = (User) session.getAttribute("user");
	    if (user == null) return "unauthorized";

	    Optional<Expense> opt = repoExpense.findById(id);
	    if (opt.isPresent()) {
	        Expense expense = opt.get();
	        if (expense.getUser().getId().equals(user.getId())) {
	            repoExpense.delete(expense);
	            balanceService.recalculate(user); // 삭제 후 잔액 재계산
	            return "success";
	        }
	    }
	    return "fail";
	}

}
