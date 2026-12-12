package com.sakib.splitSense.controller;

import com.sakib.splitSense.model.BalanceEntry;
import com.sakib.splitSense.model.CreateExpenseRequest;
import com.sakib.splitSense.model.Expense;
import com.sakib.splitSense.model.User;
import com.sakib.splitSense.service.ExpenseService;
import com.sakib.splitSense.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {

    @Autowired
    private ExpenseService expenseService;

    @Autowired
    private UserService userService;

    @GetMapping("/group/{groupId}/balances")
    public List<BalanceEntry> getGroupBalances(@PathVariable Long groupId) {
        Map<User, BigDecimal> balances = expenseService.getGroupBalances(groupId);
        List<BalanceEntry> result = new ArrayList<>();
        for (Map.Entry<User, BigDecimal> entry : balances.entrySet()) {
            result.add(new BalanceEntry(entry.getKey().getId(), entry.getKey().getName(), entry.getValue()));
        }
        return result;
    }

    // Body: { "groupId": 1, "description": "Groceries", "amount": 10.00, "paidById": 1 }
    @PostMapping
    public Expense createExpense(@Valid @RequestBody CreateExpenseRequest request) {
        User paidBy = userService.getUserById(request.getPaidById());
        return expenseService.createExpenseSplitEvenly(
                request.getGroupId(),
                request.getDescription(),
                request.getAmount(),
                paidBy,
                request.getParticipantIds()
        );
    }

    @GetMapping("/group/{groupId}")
    public List<Expense> getExpensesByGroup(@PathVariable Long groupId) {
        return expenseService.getExpensesByGroup(groupId);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteExpense(@PathVariable Long id) {
        expenseService.deleteExpense(id);
        return ResponseEntity.noContent().build();
    }
}