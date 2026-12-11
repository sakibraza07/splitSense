package com.sakib.splitSense.repository;

import com.sakib.splitSense.model.Group;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;
public interface GroupRepository extends JpaRepository<Group, Long> {
    List<Group> findByMembers_Id(Long userId);
    boolean existsByIdAndMembers_Id(Long groupId, Long userId);
    Optional<Group> findByInviteCode(String inviteCode);

}