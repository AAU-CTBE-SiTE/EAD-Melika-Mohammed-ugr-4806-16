package com.site.ai_service.repo;

import com.site.ai_service.entity.CustomerOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CustomerOrderRepo extends JpaRepository<CustomerOrder, Long> {

    // SELECT * FROM customer_orders WHERE customer_id = ? ORDER BY id
    List<CustomerOrder> findByCustomerIdOrderByIdAsc(Long customerId);
}
