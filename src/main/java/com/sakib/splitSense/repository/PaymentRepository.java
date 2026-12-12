package com.sakib.splitSense.repository;

import com.sakib.splitSense.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByGroupId(Long groupId);
    void deleteByGroupId(Long groupId);
}