package com.sakib.splitSense.service;

import com.sakib.splitSense.model.Group;
import com.sakib.splitSense.model.User;
import com.sakib.splitSense.repository.GroupRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class AccessGuard {

    private final GroupRepository groupRepo;

    public AccessGuard(GroupRepository groupRepo) {
        this.groupRepo = groupRepo;
    }

    // Is the user a member of this group? If not, act like the group doesn't exist (404).
    public Group requireMember(Long groupId, User user) {
        Group group = groupRepo.findById(groupId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Group not found"));
        if (!groupRepo.existsByIdAndMembers_Id(groupId, user.getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Group not found");
        }
        return group;
    }

    // Member AND the creator of the group. A member who isn't the owner gets 403 (forbidden).
    public Group requireOwner(Long groupId, User user) {
        Group group = requireMember(groupId, user);
        if (!isOwner(group, user)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the group owner can do this");
        }
        return group;
    }

    public boolean isOwner(Group group, User user) {
        return group.getCreatedBy() != null
                && group.getCreatedBy().getId().equals(user.getId());
    }
}