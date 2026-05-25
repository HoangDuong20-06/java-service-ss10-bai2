package org.test.bai2.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.test.bai2.modal.UserAccount;

import java.util.Optional;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {
    Optional<UserAccount> findByUserId(Long userId);
}
