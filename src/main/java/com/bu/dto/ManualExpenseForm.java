package com.bu.dto;

import java.time.LocalDate;

public class ManualExpenseForm {
    
    private LocalDate date;     // 지출 날짜
    private String store;       // 사용처
    private int amount;         // 금액
    private String type;        // 입금 or 출금
    private Integer balance;    // 잔액 (선택)
    private String category;    // 카테고리 (선택)
    private String memo;        // 메모 (선택)
    
    private Integer deposit;


    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getStore() {
        return store;
    }

    public void setStore(String store) {
        this.store = store;
    }

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Integer getBalance() {
        return balance;
    }

    public void setBalance(Integer balance) {
        this.balance = balance;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getMemo() {
        return memo;
    }

    public void setMemo(String memo) {
        this.memo = memo;
    }

	public Integer getDeposit() {
		return deposit;
	}

	public void setDeposit(Integer deposit) {
		this.deposit = deposit;
	}
}