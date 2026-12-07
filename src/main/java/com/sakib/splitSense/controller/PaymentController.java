package com.sakib.splitSense.controller;

import com.sakib.splitSense.model.CreatePaymentRequest;
import com.sakib.splitSense.model.Payment;
import com.sakib.splitSense.service.ExpenseService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    @Autowired
    private ExpenseService expenseService;

    @PostMapping
    public Payment createPayment(@Valid @RequestBody CreatePaymentRequest request) {
        return expenseService.recordPayment(
                request.getGroupId(),
                request.getFromUserId(),
                request.getToUserId(),
                request.getAmount()
        );
    }

    @GetMapping("/group/{groupId}")
    public List<Payment> getPaymentsByGroup(@PathVariable Long groupId) {
        return expenseService.getPaymentsByGroup(groupId);
    }
}