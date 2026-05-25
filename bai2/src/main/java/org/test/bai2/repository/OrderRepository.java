package org.test.bai2.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.test.bai2.modal.Order;

public interface OrderRepository extends JpaRepository<Order, Long> {
}
