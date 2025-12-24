package com.bu.dto;

import java.time.LocalDate;

public class DaySummaryDTO {
	private LocalDate date;
	private int totalWithdrawal;
	private int latestBalance;
	
	public DaySummaryDTO(LocalDate date, int totalWithdrawal, int latestBalance) {
		super();
		this.date = date;
		this.totalWithdrawal = totalWithdrawal;
		this.latestBalance = latestBalance;
	}

	public LocalDate getDate() {
		return date;
	}

	public void setDate(LocalDate date) {
		this.date = date;
	}

	public int getTotalWithdrawal() {
		return totalWithdrawal;
	}

	public void setTotalWithdrawal(int totalWithdrawal) {
		this.totalWithdrawal = totalWithdrawal;
	}

	public int getLatestBalance() {
		return latestBalance;
	}

	public void setLatestBalance(int latestBalance) {
		this.latestBalance = latestBalance;
	}

}
