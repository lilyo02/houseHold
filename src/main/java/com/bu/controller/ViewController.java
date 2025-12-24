package com.bu.controller;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.bu.dto.OCRItem;
import com.bu.entity.Expense;
import com.bu.entity.Inquiry;
import com.bu.entity.User;
import com.bu.repository.RepoExpense;
import com.bu.repository.RepoInquiry;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpSession;

@Controller
public class ViewController {
	
	@Autowired
	private RepoExpense repoExpense;
	
	@Autowired
	private RepoInquiry repoInquiry;
	
	
	@GetMapping("/write")
	public String writePage(Model m) {
		m.addAttribute("categories", List.of("식비, 교통비, 문화생활, 통신비, 생필품, 기타"));
		return "write";
	}
	
	@GetMapping("/ocr-view")
	@ResponseBody
	public List<OCRItem> viewOCRData() throws IOException {
		System.out.println("OCRView 진입");
	    ObjectMapper mapper = new ObjectMapper();
	    File file = new File("uploads/ocr_result.json");
	    OCRItem[] items = mapper.readValue(file, OCRItem[].class);
	    return Arrays.asList(items);
	}

	@GetMapping("/ocr-save")
	@ResponseBody
	public String saveOCRData() throws IOException {
	    ObjectMapper objectMapper = new ObjectMapper();
	    File file = new File("uploads/ocr_result.json");

	    List<OCRItem> items = objectMapper.readValue(file, new TypeReference<List<OCRItem>>() {});

	    // OCRItem → Expense 변환
	    List<Expense> records = items.stream().map(item -> {
	        Expense expense = new Expense();
	        expense.setExpenseDate(item.getDate());
	        expense.setStore(item.getStore());
	        expense.setAmount(item.getWithdrawal());
	        expense.setBalance(item.getBalance());
	        expense.setSource("ocr");
	        return expense;
	    }).toList();

	    // DB 저장
	    repoExpense.saveAll(records);

	    return "✅ 저장 완료!";
	}

	@GetMapping("/list")
	public ResponseEntity<List<Expense>> getOCRItems() {
	    List<Expense> items = repoExpense.findAll();
	    return ResponseEntity.ok(items);
	}

	@GetMapping("/contact")
	public String showContactForm(HttpSession session, Model m) {
	    User user = (User) session.getAttribute("user");
	    if (user == null) return "redirect:/login";

	    m.addAttribute("username", user.getUsername());
	    return "contact";
	}

	@PostMapping("/contact")
	public String submitInquiry(@RequestParam String title,
	                            @RequestParam String content,
	                            HttpSession session) {
	    User user = (User) session.getAttribute("user");
	    if (user == null) return "redirect:/login";

	    Inquiry inq = new Inquiry();
	    inq.setTitle(title);
	    inq.setContent(content);
	    inq.setCreatedAt(LocalDateTime.now());
	    inq.setUser(user);
	    repoInquiry.save(inq);

	    return "redirect:/main";
	}

}
