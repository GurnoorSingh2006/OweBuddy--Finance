package com.owebuddy.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.owebuddy.model.Group;
import com.owebuddy.model.User;

@Repository
public interface GroupRepository extends JpaRepository<Group, Long> {
    List<Group> findByUser(User user);
    Optional<Group> findByIdAndUser(Long id, User user);
}
