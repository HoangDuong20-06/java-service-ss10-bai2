package org.test.bai2.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.test.bai2.modal.User;

public interface UserRepository extends JpaRepository<User, Long> {}
