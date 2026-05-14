package com.bu.dto;

import java.time.LocalDate;

public class DaySummaryDTO {
	private LocalDate date;
	private int totalWithdrawal;
	private int totalDeposit;
	
	public DaySummaryDTO(LocalDate date, int totalWithdrawal, int totalDeposit) {
		super();
		this.date = date;
		this.totalWithdrawal = totalWithdrawal;
		this.totalDeposit= totalDeposit;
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

	public int getTotalDeposit() {
		return totalDeposit;
	}

	public void setTotalDeposit(int totalDeposit) {
		this.totalDeposit = totalDeposit;
	}

}
