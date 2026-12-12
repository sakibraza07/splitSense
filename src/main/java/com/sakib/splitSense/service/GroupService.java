package com.sakib.splitSense.service;

import com.sakib.splitSense.model.Group;
import com.sakib.splitSense.model.User;
import com.sakib.splitSense.repository.ExpenseParticipantRepository;
import com.sakib.splitSense.repository.ExpenseRepository;
import com.sakib.splitSense.repository.GroupRepository;
import com.sakib.splitSense.repository.PaymentRepository;
import com.sakib.splitSense.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;

@Service
public class GroupService {

    private final GroupRepository groupRepo;
    private final UserRepository userRepo;
    private final AccessGuard guard;
    private final CurrentUser currentUser;
    private final ExpenseRepository expenseRepo;
    private final ExpenseParticipantRepository participantRepo;
    private final PaymentRepository paymentRepo;

    public GroupService(GroupRepository groupRepo, UserRepository userRepo,
                        AccessGuard guard, CurrentUser currentUser,
                        ExpenseRepository expenseRepo,
                        ExpenseParticipantRepository participantRepo,
                        PaymentRepository paymentRepo) {
        this.groupRepo = groupRepo;
        this.userRepo = userRepo;
        this.guard = guard;
        this.currentUser = currentUser;
        this.expenseRepo = expenseRepo;
        this.participantRepo = participantRepo;
        this.paymentRepo = paymentRepo;
    }

    // Creator becomes the owner and the first member
    public Group createGroup(String name) {
        User me = currentUser.get();
        Group group = new Group();
        group.setName(name);
        group.setCreatedBy(me);
        group.setMembers(new ArrayList<>(List.of(me)));
        return groupRepo.save(group);
    }

    // Only groups I belong to
    public List<Group> getMyGroups() {
        return groupRepo.findByMembers_Id(currentUser.get().getId());
    }

    public Group getGroupById(Long id) {
        return guard.requireMember(id, currentUser.get());
    }

    // Any member can add people
    public Group addMember(Long groupId, String email) {
        Group group = guard.requireMember(groupId, currentUser.get());
        User newMember = userRepo.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No account with that email"));
        boolean already = group.getMembers().stream()
                .anyMatch(u -> u.getId().equals(newMember.getId()));
        if (!already) {
            group.getMembers().add(newMember);
        }
        return groupRepo.save(group);
    }

    // Only the owner can rename
    public Group updateGroup(Long id, String name) {
        Group group = guard.requireOwner(id, currentUser.get());
        group.setName(name);
        return groupRepo.save(group);
    }

    // Only the owner can delete. All or nothing: if any step fails, nothing is deleted
    @Transactional
    public void deleteGroup(Long id) {
        Group group = guard.requireOwner(id, currentUser.get());
        participantRepo.deleteByExpense_Group_Id(id);
        expenseRepo.deleteByGroupId(id);
        paymentRepo.deleteByGroupId(id);
        groupRepo.delete(group);
    }

    // Owner can remove anyone; members can only remove themselves (leave)
    public Group removeMember(Long groupId, Long userIdToRemove) {
        User me = currentUser.get();
        Group group = guard.requireMember(groupId, me);
        boolean leavingMyself = me.getId().equals(userIdToRemove);

        if (!leavingMyself && !guard.isOwner(group, me)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the owner can remove others");
        }
        if (leavingMyself && guard.isOwner(group, me)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Owner can't leave; delete the group instead");
        }
        group.getMembers().removeIf(u -> u.getId().equals(userIdToRemove));
        return groupRepo.save(group);
    }

    // no 0/O or 1/I/L, so codes are easy to type
    private static final String CODE_CHARS = "ABCDEFGHJKMNPQRSTUVWXYZ23456789";
    private final SecureRandom random = new SecureRandom();

    private String newCode() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            sb.append(CODE_CHARS.charAt(random.nextInt(CODE_CHARS.length())));
        }
        return sb.toString();
    }

    // Any member can see the code; it's created the first time
    public String getInviteCode(Long groupId) {
        Group group = guard.requireMember(groupId, currentUser.get());
        if (group.getInviteCode() == null) {
            group.setInviteCode(newCode());
            groupRepo.save(group);
        }
        return group.getInviteCode();
    }

    // Owner only: the old code stops working
    public String resetInviteCode(Long groupId) {
        Group group = guard.requireOwner(groupId, currentUser.get());
        group.setInviteCode(newCode());
        groupRepo.save(group);
        return group.getInviteCode();
    }

    public Group joinGroup(String code) {
        User me = currentUser.get();
        Group group = groupRepo.findByInviteCode(code.trim().toUpperCase())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Invalid invite code"));
        boolean already = group.getMembers().stream()
                .anyMatch(u -> u.getId().equals(me.getId()));
        if (!already) {
            group.getMembers().add(me);
            groupRepo.save(group);
        }
        return group;
    }
}