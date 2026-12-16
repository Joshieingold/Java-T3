package ITSD.repository;

import org.springframework.data.repository.CrudRepository;
import ITSD.entity.Customer;

public interface CustomerRepo extends CrudRepository<Customer, Integer> {
    Customer findById(int id);
    Customer findByCustomerName(String name);
    Customer findByEmail(String email);
}
