package com.sakib.splitSense.repository;

import com.sakib.splitSense.model.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    List<Expense> findByGroupId(Long groupId);
    void deleteByGroupId(Long groupId);
}