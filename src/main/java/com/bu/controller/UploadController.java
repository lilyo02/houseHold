package com.bu.controller;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.bu.dto.ManualExpenseForm;
import com.bu.dto.OCRItem;
import com.bu.entity.Expense;
import com.bu.entity.User;
import com.bu.repository.RepoExpense;
import com.bu.service.BalanceService;
import com.bu.service.VisionService;

import jakarta.servlet.http.HttpSession;

@Controller
public class UploadController {

    @Autowired
    private VisionService visionService;
    
    @Autowired
	private RepoExpense repoExpense;
    
    @Autowired
    private BalanceService balanceService;
    

    @GetMapping("/upload")
    public String uploadPage(HttpSession session) {
    	User loginUser = (User) session.getAttribute("user");
        if (loginUser == null) {
            return "redirect:/login";
        }
        return "upload";
    }

    @PostMapping("/upload")
    public String handleFileUpload(@RequestParam("file") MultipartFile file, HttpSession session, Model m) {
        if (file.isEmpty()) {
            m.addAttribute("message", "파일이 비어있습니다");
            return "upload";
        }

        try {
            // 파일 저장 경로 생성
            String uploadDir = System.getProperty("user.dir") + "/uploads/";
            File dir = new File(uploadDir);
            if (!dir.exists()) dir.mkdirs();

            // 파일 저장
            String newFilename = "receipt_" + System.currentTimeMillis() + ".jpg";
            String filePath = uploadDir + newFilename;
            file.transferTo(new File(filePath));
            
            ProcessBuilder pb = new ProcessBuilder("python", "ocr-python/preprocess.py", newFilename);
            pb.directory(new File(System.getProperty("user.dir")));
            pb.redirectErrorStream(true);
            
            Process process = pb.start();
            
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    System.out.println("[Python] " + line);
                }
            }

            process.waitFor();

            // OCR로 텍스트 추출
            String processedPath = uploadDir + "processed_" + newFilename;
            List<OCRItem> items = visionService.extractAndParseItems(processedPath);
            
            User loginUser = (User) session.getAttribute("user");
            visionService.extractAndSaveItems(filePath, loginUser); 
            balanceService.recalculate(loginUser);
            
            m.addAttribute("message", "파일 업로드 및 OCR 성공!");
            m.addAttribute("filePath", filePath);
            m.addAttribute("items", items);
            
            return "redirect:/main";

        } catch (IOException e) {
            e.printStackTrace();
            m.addAttribute("message", "파일 저장 중 오류 발생: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            m.addAttribute("message", "OCR 처리 중 오류 발생: " + e.getMessage());
        }
        return "upload";
    }
    
    @PostMapping("/manual")
    public String saveManual(@ModelAttribute ManualExpenseForm form, HttpSession session) {
        User loginUser = (User) session.getAttribute("user");

        Expense expense = new Expense();
        expense.setUser(loginUser);
        expense.setExpenseDate(form.getDate());
        expense.setStore(form.getStore());
        expense.setSource("manual");
        expense.setType(form.getType());
        expense.setCategory(form.getCategory());
        expense.setDateTime(form.getDate().atStartOfDay());

        if ("입금".equals(form.getType())) {
            expense.setDeposit(form.getAmount());
            expense.setAmount(0);
        } else {
            expense.setAmount(form.getAmount());
            expense.setDeposit(null);
        }

        Optional<Expense> last = repoExpense.findTopByUserOrderByDateTimeDesc(loginUser);
        int lastBalance = last.map(Expense::getBalance).orElse(0);
        int updated = "입금".equals(form.getType()) ? lastBalance + form.getAmount() : lastBalance - form.getAmount();
        expense.setBalance(updated);

        repoExpense.save(expense);
        balanceService.recalculate(loginUser);
        
        return "redirect:/main";
    }

}
