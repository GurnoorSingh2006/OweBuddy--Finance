package com.owebuddy.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.owebuddy.model.Friend;
import com.owebuddy.model.User;

@Repository
public interface FriendRepository extends JpaRepository<Friend, Long> {
    List<Friend> findByUser(User user);
    Optional<Friend> findByIdAndUser(Long id, User user);
    Optional<Friend> findByNameIgnoreCaseAndUser(String name, User user);
    boolean existsByNameIgnoreCaseAndUser(String name, User user);
}
