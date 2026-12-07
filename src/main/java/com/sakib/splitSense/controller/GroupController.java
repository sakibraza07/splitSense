package com.sakib.splitSense.controller;

import com.sakib.splitSense.model.AddMemberRequest;
import com.sakib.splitSense.model.CreateGroupRequest;
import com.sakib.splitSense.model.Group;
import com.sakib.splitSense.service.GroupService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/groups")
public class GroupController {

    @Autowired
    private GroupService groupService;

    @PostMapping
    public Group createGroup(@Valid @RequestBody CreateGroupRequest request) {
        return groupService.createGroup(request.getName());
    }

    @GetMapping
    public List<Group> getAllGroups() {
        return groupService.getMyGroups();
    }

    @GetMapping("/{id}")
    public Group getGroupById(@PathVariable Long id) {
        return groupService.getGroupById(id);
    }

    @PostMapping("/{groupId}/members")
    public Group addMember(@PathVariable Long groupId, @Valid @RequestBody AddMemberRequest request) {
        return groupService.addMember(groupId, request.getUserId());
    }

    @PutMapping("/{id}")
    public Group updateGroup(@PathVariable Long id, @Valid @RequestBody CreateGroupRequest request) {
        return groupService.updateGroup(id, request.getName());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGroup(@PathVariable Long id) {
        groupService.deleteGroup(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{groupId}/members/{userId}")
    public Group removeMember(@PathVariable Long groupId, @PathVariable Long userId) {
        return groupService.removeMember(groupId, userId);
    }
}