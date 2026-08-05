package com.owebuddy.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.owebuddy.model.Friend;
import com.owebuddy.model.Settlement;
import com.owebuddy.model.User;

@Repository
public interface SettlementRepository extends JpaRepository<Settlement, Long> {
    List<Settlement> findByUser(User user);
    Optional<Settlement> findByIdAndUser(Long id, User user);
    List<Settlement> findByFromFriendOrToFriendAndUser(Friend fromFriend, Friend toFriend, User user);
}
