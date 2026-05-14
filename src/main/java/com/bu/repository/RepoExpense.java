package com.bu.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.bu.entity.Expense;
import com.bu.entity.User;

public interface RepoExpense extends JpaRepository<Expense, Long> {
	@Query(value = """
        SELECT 
        e1.expense_date,

        SUM(
            CASE 
                WHEN e1.type = '출금' THEN e1.amount 
                ELSE 0 
            END
        ) AS total_withdrawal,

        SUM(
            CASE 
                WHEN e1.type = '입금' THEN e1.deposit 
                ELSE 0 
            END
        ) AS total_deposit

        FROM expense e1
        WHERE e1.user_id = :userId

        GROUP BY e1.expense_date
        ORDER BY e1.expense_date
        """, nativeQuery = true)
	List<Object[]> getDailySummaryByUserId(@Param("userId") Long userId);

    Optional<Expense> findTopByOrderByDateTimeDesc();
    List<Expense> findByExpenseDate(LocalDate date);
    Optional<Expense> findTopByUserOrderByDateTimeDesc(User user);
    List<Expense> findByUser(User user);
    List<Expense> findByUserOrderByDateTime(User user);
    List<Expense> findByUserOrderByDateTimeAsc(User user);
    List<Expense> findByUserAndExpenseDate(User user, LocalDate date);
    List<Expense> findByUserAndBalanceIsNotNullOrderByDateTimeAsc(User user);
    List<Expense> findTop5ByUserOrderByDateTimeDesc(User user);
    List<Expense> findByUserAndExpenseDateBetween(User user, LocalDate startDate, LocalDate endDate);

    @Modifying
	@Transactional
    void deleteByUser(User user);

}
