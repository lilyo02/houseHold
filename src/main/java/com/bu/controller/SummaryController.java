package com.bu.controller;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.bu.dto.DaySummaryDTO;
import com.bu.entity.Expense;
import com.bu.entity.User;
import com.bu.repository.RepoExpense;

import jakarta.servlet.http.HttpSession;

@RestController
public class SummaryController {
	
	 @Autowired
	 private RepoExpense repoExpense;
	
	 @GetMapping("/api/summary")
	 @ResponseBody
	 public List<DaySummaryDTO> getSummary(HttpSession session) {
	     User loginUser = (User) session.getAttribute("user");
	     if (loginUser == null) {
	         return List.of(); // 로그인 안 돼있으면 빈 리스트 반환
	     }

	     List<Object[]> result = repoExpense.getDailySummaryByUserId(loginUser.getId());

	     return result.stream()
	    		    .map(row -> new DaySummaryDTO(
	    		        ((Date) row[0]).toLocalDate(),
	    		        ((Number) row[1]).intValue(),
	    		        row[2] != null ? ((Number) row[2]).intValue() : 0
	    		    ))
	    		    .collect(Collectors.toList());

	 }


	 @GetMapping("/api/expenses-by-date")
	 @ResponseBody
	 public List<Expense> getExpensesByDate(@RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
	                                        HttpSession session) {
	     User loginUser = (User) session.getAttribute("user");

	     if (loginUser == null) {
	         return List.of(); // 로그인 안 되어 있으면 빈 리스트 반환
	     }

	     return repoExpense.findByUserAndExpenseDate(loginUser, date);
	 }



}
