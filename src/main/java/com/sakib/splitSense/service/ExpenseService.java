package com.sakib.splitSense.service;

import com.sakib.splitSense.model.*;
import com.sakib.splitSense.repository.ExpenseRepository;
import com.sakib.splitSense.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ExpenseService {
    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private ExpenseRepository expenseRepository;

    @Autowired
    private GroupService groupService;

    @Autowired
    private CurrentUser currentUser;

    @Autowired
    private AccessGuard accessGuard;

    /**
     * Splits an expense evenly among all members of the group.
     */
    @Transactional
    public Expense createExpenseSplitEvenly(Long groupId, String description, BigDecimal amount, User paidBy) {
        return createExpenseSplitEvenly(groupId, description, amount, paidBy, null);
    }

    /**
     * Splits an expense evenly among the chosen members.
     * participantIds == null means everyone in the group.
     */
    @Transactional
    public Expense createExpenseSplitEvenly(Long groupId, String description, BigDecimal amount,
                                            User paidBy, List<Long> participantIds) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
        if (amount.scale() > 2) {
            throw new IllegalArgumentException("Amount can have at most 2 decimal places");
        }
        if (paidBy == null) {
            throw new IllegalArgumentException("Payer is required");
        }
        amount = amount.setScale(2);

        Group group = groupService.getGroupById(groupId);
        List<User> members = group.getMembers();

        if (members == null || members.isEmpty()) {
            throw new IllegalArgumentException("Group has no members to split with");
        }
        if (!isMember(members, paidBy.getId())) {
            throw new IllegalArgumentException("Payer is not a member of this group");
        }

        List<User> sharers = members.stream().filter(m -> !m.isDeleted()).toList();
        if (participantIds != null) {
            java.util.Set<Long> wanted = new java.util.HashSet<>(participantIds);
            sharers = sharers.stream().filter(m -> wanted.contains(m.getId())).toList();
            if (wanted.isEmpty() || sharers.size() != wanted.size()) {
                throw new IllegalArgumentException("Choose at least one person, all from this group");
            }
        }

        Expense expense = new Expense();
        expense.setDescription(description);
        expense.setAmount(amount);
        expense.setGroup(group);
        expense.setPaidBy(paidBy);

        int n = sharers.size();
        BigDecimal cent = new BigDecimal("0.01");
        BigDecimal baseShare = amount.divide(BigDecimal.valueOf(n), 2, RoundingMode.DOWN);
        BigDecimal remainder = amount.subtract(baseShare.multiply(BigDecimal.valueOf(n)));

        for (User member : sharers) {
            BigDecimal share = baseShare;
            if (remainder.signum() > 0) {
                share = share.add(cent);
                remainder = remainder.subtract(cent);
            }
            ExpenseParticipant ep = new ExpenseParticipant();
            ep.setUser(member);
            ep.setShareAmount(share);
            expense.addParticipant(ep);
        }

        return expenseRepository.save(expense);
    }
    /**
     * Only the payer of the expense or the group owner can delete it.
     */
    @Transactional
    public void deleteExpense(Long expenseId) {
        User me = currentUser.get();
        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Expense not found"));

        Group group = groupService.getGroupById(expense.getGroup().getId()); // 404 if not a member

        boolean isPayer = expense.getPaidBy().getId().equals(me.getId());
        if (!isPayer && !accessGuard.isOwner(group, me)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Only the payer or group owner can delete this expense");
        }
        expenseRepository.delete(expense); // participants deleted too (cascade)
    }

    @Transactional
    public Payment recordPayment(Long groupId, Long fromUserId, Long toUserId, BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
        if (amount.scale() > 2) {
            throw new IllegalArgumentException("Amount can have at most 2 decimal places");
        }
        if (fromUserId.equals(toUserId)) {
            throw new IllegalArgumentException("fromUserId and toUserId must be different");
        }

        // Only the payer or the receiver can record a payment
        User me = currentUser.get();
        if (!me.getId().equals(fromUserId) && !me.getId().equals(toUserId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "You can only record payments you made or received");
        }

        Group group = groupService.getGroupById(groupId);
        User fromUser = userService.getUserById(fromUserId);
        User toUser = userService.getUserById(toUserId);

        List<User> members = group.getMembers();
        if (!isMember(members, fromUserId) || !isMember(members, toUserId)) {
            throw new IllegalArgumentException("Both users must be members of this group");
        }

        Payment payment = new Payment();
        payment.setGroup(group);
        payment.setFromUser(fromUser);
        payment.setToUser(toUser);
        payment.setAmount(amount.setScale(2));

        return paymentRepository.save(payment);
    }

    @Transactional(readOnly = true)
    public List<Payment> getPaymentsByGroup(Long groupId) {
        groupService.getGroupById(groupId); // membership check
        return paymentRepository.findByGroupId(groupId);
    }

    @Transactional(readOnly = true)
    public List<Expense> getExpensesByGroup(Long groupId) {
        groupService.getGroupById(groupId); // membership check
        return expenseRepository.findByGroupId(groupId);
    }

    /**
     * Positive balance = the group owes this person. Negative = this person owes the group.
     */
    @Transactional(readOnly = true)
    public Map<User, BigDecimal> getGroupBalances(Long groupId) {
        groupService.getGroupById(groupId); // membership check

        Map<Long, BigDecimal> totals = new LinkedHashMap<>();
        Map<Long, User> users = new HashMap<>();

        for (Expense expense : expenseRepository.findByGroupId(groupId)) {
            applyDelta(totals, users, expense.getPaidBy(), expense.getAmount());
            for (ExpenseParticipant ep : expense.getParticipants()) {
                applyDelta(totals, users, ep.getUser(), ep.getShareAmount().negate());
            }
        }

        for (Payment payment : paymentRepository.findByGroupId(groupId)) {
            applyDelta(totals, users, payment.getFromUser(), payment.getAmount());
            applyDelta(totals, users, payment.getToUser(), payment.getAmount().negate());
        }

        Map<User, BigDecimal> result = new LinkedHashMap<>();
        for (Map.Entry<Long, BigDecimal> e : totals.entrySet()) {
            result.put(users.get(e.getKey()), e.getValue());
        }
        return result;
    }

    private boolean isMember(List<User> members, Long userId) {
        return members != null && members.stream().anyMatch(m -> m.getId().equals(userId));
    }

    private void applyDelta(Map<Long, BigDecimal> totals, Map<Long, User> users, User user, BigDecimal delta) {
        users.putIfAbsent(user.getId(), user);
        totals.merge(user.getId(), delta, BigDecimal::add);
    }
}