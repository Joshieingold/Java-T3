package ITSD.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ITSD.entity.CustomerOrder;

import java.util.List;

public interface CustomerOrderRepo extends JpaRepository<CustomerOrder, Integer> {
    List<CustomerOrder> findByCustomerId(int customerId);
//    List<Order> findByCustomerEmailOrderByOrderPlacedDateDesc(String email);
}