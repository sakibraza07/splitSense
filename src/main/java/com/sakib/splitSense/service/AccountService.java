package com.sakib.splitSense.service;

import com.sakib.splitSense.model.Group;
import com.sakib.splitSense.model.User;
import com.sakib.splitSense.repository.GroupRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.Objects;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AccountService {

    private final CurrentUser currentUser;
    private final PasswordEncoder passwordEncoder;
    private final GroupRepository groupRepo;
    private final GroupService groupService;
    private final ExpenseService expenseService;

    public AccountService(CurrentUser currentUser, PasswordEncoder passwordEncoder,
                          GroupRepository groupRepo, GroupService groupService,
                          ExpenseService expenseService) {
        this.currentUser = currentUser;
        this.passwordEncoder = passwordEncoder;
        this.groupRepo = groupRepo;
        this.groupService = groupService;
        this.expenseService = expenseService;
    }

    // All or nothing: if any step fails, the account stays as it was
    @Transactional
    public void deleteMyAccount(String password) {
        User me = currentUser.get();
        // 400, not 401: the app treats 401 as "log out"
        if (me.getPasswordHash() == null || !passwordEncoder.matches(password, me.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Wrong password");
        }

        for (Group group : groupRepo.findByMembers_Id(me.getId())) {
            List<User> others = group.getMembers().stream()
                    .filter(u -> !u.getId().equals(me.getId()) && !u.isDeleted())
                    .toList();

            if (others.isEmpty()) {           // nobody left to use this group
                group.setCreatedBy(me);
                groupService.deleteGroup(group.getId());
                continue;
            }

            if (group.getCreatedBy() != null && group.getCreatedBy().getId().equals(me.getId())) {
                group.setCreatedBy(others.get(0));
            }

            // stay in the group only while money is still owed, so it can be settled
            boolean settled = expenseService.getGroupBalances(group.getId()).entrySet().stream()
                    .filter(e -> e.getKey().getId().equals(me.getId()))
                    .allMatch(e -> e.getValue().compareTo(BigDecimal.ZERO) == 0);
            if (settled) {
                group.getMembers().removeIf(u -> u.getId().equals(me.getId()));
            }
        }

        me.setName("Deleted user");
        me.setEmail("deleted-" + me.getId() + "@deleted.invalid");
        me.setPasswordHash(null);
        me.setUpiId(null);
        me.setAvatar(null);
        me.setDeletedAt(LocalDateTime.now());
    }
        @Transactional
        public void changeMyPassword (String currentPassword, String newPassword){
            User me = currentUser.get();
            // 400, not 401: the app treats 401 as "log out"
            if (me.getPasswordHash() == null || !passwordEncoder.matches(currentPassword, me.getPasswordHash())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Current password is wrong");
            }
            me.setPasswordHash(passwordEncoder.encode(newPassword));
        }
    @Transactional(readOnly = true)
    public byte[] getVisibleAvatar(Long userId) {
        User me = currentUser.get();
        if (userId.equals(me.getId())) return me.getAvatar();
        // only people who share a group with you
        return groupRepo.findByMembers_Id(me.getId()).stream()
                .flatMap(g -> g.getMembers().stream())
                .filter(u -> u.getId().equals(userId))
                .map(User::getAvatar)
                .filter(Objects::nonNull)
                .findFirst()
                .orElse(null);
    }
    }
