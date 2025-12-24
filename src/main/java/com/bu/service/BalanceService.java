package com.bu.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bu.entity.Expense;
import com.bu.entity.User;
import com.bu.repository.RepoExpense;

@Service
public class BalanceService {

    @Autowired
    private RepoExpense repoExpense;

    public void recalculate(User user) {
        List<Expense> expenses = repoExpense.findByUserOrderByDateTimeAsc(user);

        // 1. 가장 먼저 등장하는 balance != null 인 거래를 찾아 기준 잔액으로 삼기
        Integer baseBalance = null;
        int baseIndex = -1;

        for (int i = 0; i < expenses.size(); i++) {
            if (expenses.get(i).getBalance() != null) {
                baseBalance = expenses.get(i).getBalance();
                baseIndex = i;
                break;
            }
        }

        // 2. 기준 잔액이 없다면 0원으로 시작
        if (baseBalance == null) {
            baseBalance = 0;
            baseIndex = 0;
        }

        // 3. 기준 잔액 이후의 모든 거래들에 대해 잔액 누적 계산
        int balance = baseBalance;

        for (int i = baseIndex + 1; i < expenses.size(); i++) {
            Expense e = expenses.get(i);

            int deposit = e.getDeposit() != null ? e.getDeposit() : 0;
            int withdrawal = e.getAmount() != null ? e.getAmount() : 0;

            if ("입금".equals(e.getType())) {
                balance += deposit;
            } else if ("출금".equals(e.getType())) {
                balance -= withdrawal;
            }

            e.setBalance(balance);
        }

        // 4. repo에 반영
        repoExpense.saveAll(expenses);
    }
}