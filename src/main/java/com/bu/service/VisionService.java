package com.bu.service;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bu.dto.OCRItem;
import com.bu.entity.Expense;
import com.bu.entity.User;
import com.bu.repository.RepoExpense;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;

@Service
public class VisionService {

    @Autowired
    private RepoExpense repoExpense;

    @Autowired
    private BalanceService balanceService;
    

    public void extractAndSaveItems(String filePath, User user) {
        List<OCRItem> items = new ArrayList<>(extractAndParseItems(filePath));

        // OCR 결과 JSON으로 저장
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.registerModule(new JavaTimeModule());
            File jsonFile = new File("uploads/ocr_result.json");
            mapper.writeValue(jsonFile, items);
            System.out.println("📄 ocr_result.json 저장 완료");
        } catch (Exception e) {
            System.out.println("❌ JSON 저장 실패");
            e.printStackTrace();
        }

        // 인식된 항목이 없을 경우 중단
        if (items.isEmpty()) {
            System.out.println("❌ OCR 결과가 없습니다.");
            return;
        }

        // 기존 기준 잔액이 존재하는 내역
        List<Expense> currentBase = repoExpense.findByUserAndBalanceIsNotNullOrderByDateTimeAsc(user);
        items.sort(Comparator.comparing(OCRItem::getDateTime));
        OCRItem newEarliest = items.get(0);

        // 새로운 기준 잔액이 기존보다 빠르면 기준 재설정
        AtomicBoolean shouldReplaceBase = new AtomicBoolean(false);
        if (!currentBase.isEmpty()) {
            if (newEarliest.getDateTime().isBefore(currentBase.get(0).getDateTime())) {
                shouldReplaceBase.set(true);
            }
        }

        if (shouldReplaceBase.get()) {
            currentBase.forEach(e -> e.setBalance(null));
            repoExpense.saveAll(currentBase);
        }

        // OCR 항목 → Expense로 변환
        AtomicBoolean isFirst = new AtomicBoolean(true);
        List<Expense> expenses = items.stream().map(item -> {
            Expense e = new Expense();
            e.setUser(user);
            e.setExpenseDate(item.getDate());
            e.setDateTime(item.getDateTime());
            e.setStore(item.getStore());
            e.setType(item.getType());
            e.setAmount("출금".equals(item.getType()) ? item.getWithdrawal() : 0);
            e.setDeposit("입금".equals(item.getType()) ? item.getDeposit() : null);
            e.setSource("ocr");

            // 잘못된 기준 잔액(예: 0 또는 null 또는 음수)일 경우, 다음 balance가 정상 값이면 그걸 기준으로 삼음
            if ((shouldReplaceBase.get() || currentBase.isEmpty())
                    && isFirst.get()
                    && item.getBalance() != null
                    && item.getBalance() > 0) {
                e.setBalance(item.getBalance());
                isFirst.set(false); // 기준 잔액 한 번만 설정
            } else {
                e.setBalance(null);
            }

            return e;
        }).toList();

        repoExpense.saveAll(expenses);
        balanceService.recalculate(user);

        System.out.println("📦 OCR 결과 Expense 테이블에 저장 완료");
    }

    public List<OCRItem> extractAndParseItems(String filePath) {
        Tesseract tesseract = new Tesseract();
        tesseract.setDatapath("C:/Tesseract-OCR/tessdata");
        tesseract.setLanguage("kor+eng");
        tesseract.setPageSegMode(6);

        try {
            File image = new File(filePath);
            if (!image.exists()) {
                throw new RuntimeException("이미지 파일 없음: " + filePath);
            }

            String rawText = tesseract.doOCR(image);

            // 원문 출력
            System.out.println("📝 OCR 결과 원문 ↓↓↓↓↓↓");
            System.out.println(rawText);

            return parseTextToItems(rawText);
        } catch (TesseractException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    private List<OCRItem> parseTextToItems(String rawText) {
        List<OCRItem> items = new ArrayList<>();
        String[] lines = rawText.split("\n");

        OCRItem current = null;

        for (String line : lines) {
            line = line.trim();

            // 날짜 + 시간 패턴
            if (line.matches("^20\\d{2}\\.\\d{2}\\.\\d{2} \\d{2}:\\d{2}:\\d{2}$")) {
                if (current != null) items.add(current);
                current = new OCRItem();
                LocalDateTime dt = LocalDateTime.parse(line, DateTimeFormatter.ofPattern("yyyy.MM.dd HH:mm:ss"));
                current.setDate(dt.toLocalDate());
                current.setDateTime(dt);
            }

            // 출금 인식
            else if (line.replaceAll("\\s+", "").matches(".*(출금|줄금).*")) {
                int amount = extractNumber(line);
                if (current != null) {
                    current.setWithdrawal(amount);
                    current.setType("출금");
                }
            }

            // 입금 인식
            else if (line.replaceAll("\\s+", "").matches(".*입금.*")) {
                int amount = extractNumber(line);
                if (current != null) {
                    current.setDeposit(amount);
                    current.setType("입금");
                }
            }

            // 잔액 인식
            else if (line.replaceAll("\\s+", "").contains("잔액")) {
                int amount = extractNumber(line);
                if (current != null) {
                    current.setBalance(amount);
                    System.out.println("💰 잔액 인식됨: " + amount);
                }
            }

            // 사용처 인식
            else if (!line.isBlank() && current != null && current.getStore() == null) {
                current.setStore(line);
            }
        }

        if (current != null) items.add(current);
        return items;
    }

    private int extractNumber(String line) {
        // 원문 출력
        System.out.println("💳 원문: " + line);

        // 숫자와 쉼표만 남김
        String cleaned = line.replaceAll("[^0-9,]", "");

        // 쉼표 제거
        String numeric = cleaned.replaceAll(",", "");

        // 자릿수 2자리 이상만 인정 (ex. 10원 이상)
        if (numeric.length() < 2) {
            System.out.println("⚠️ 숫자 너무 작아서 무시됨: " + numeric);
            return 0;
        }

        try {
            int result = Integer.parseInt(numeric);
            System.out.println("🧮 숫자: " + result);
            return result;
        } catch (NumberFormatException e) {
            System.out.println("❌ 숫자 변환 실패: " + numeric);
            return 0;
        }
    }
}
