package com.bu.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class OCRItem {
	private LocalDate date;
	private LocalDateTime dateTime;
	private String store;
	private Integer withdrawal;
	private Integer balance;
	
	private Integer deposit;
	private String type;;
	
	public OCRItem() {}

	public LocalDate getDate() {
		return date;
	}

	public void setDate(LocalDate date) {
		this.date = date;
	}

	public LocalDateTime getDateTime() {
		return dateTime;
	}

	public void setDateTime(LocalDateTime dateTime) {
		this.dateTime = dateTime;
	}

	public String getStore() {
		return store;
	}

	public void setStore(String store) {
		this.store = store;
	}

	public Integer getWithdrawal() {
		return withdrawal;
	}

	public void setWithdrawal(Integer withdrawal) {
		this.withdrawal = withdrawal;
	}

	public Integer getBalance() {
		return balance;
	}

	public void setBalance(Integer balance) {
		this.balance = balance;
	}

	public Integer getDeposit() {
		return deposit;
	}

	public void setDeposit(Integer deposit) {
		this.deposit = deposit;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

}
