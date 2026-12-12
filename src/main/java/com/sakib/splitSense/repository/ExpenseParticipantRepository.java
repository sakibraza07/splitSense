package com.sakib.splitSense.repository;

import com.sakib.splitSense.model.ExpenseParticipant;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ExpenseParticipantRepository extends JpaRepository<ExpenseParticipant, Long> {
    List<ExpenseParticipant> findByUserId(Long userId);
    void deleteByExpense_Group_Id(Long groupId);
}