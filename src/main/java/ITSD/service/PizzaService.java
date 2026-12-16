package ITSD.service;

import ITSD.entity.Customer;
import ITSD.entity.CustomerOrder;
import ITSD.entity.PizzaCrust;
import ITSD.entity.PizzaSize;
import ITSD.repository.CustomerOrderRepo;
import ITSD.repository.PizzaCrustRepo;
import ITSD.repository.PizzaSizeRepo;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PizzaService {
    LoginService loginService;
    CustomerOrderRepo orderRepo;
    PizzaSizeRepo sizeRepo;
    PizzaCrustRepo crustRepo;

    public PizzaService(LoginService loginService, CustomerOrderRepo orderRepo, PizzaSizeRepo sizeRepo, PizzaCrustRepo crustRepo) {
        this.loginService = loginService;
        this.orderRepo = orderRepo;
        this.sizeRepo = sizeRepo;
        this.crustRepo = crustRepo;
    }

    public List<PizzaSize> getPizzaSizes() {
        return sizeRepo.findAll();
    }

    public List<PizzaCrust> getPizzaCrusts() {
        return crustRepo.findAll();
    }

    public List<CustomerOrder> getOrders(Customer c) {
        return orderRepo.findByCustomerId(c.getId());
    }

    public CustomerOrder getOrder(int orderId) {
        return orderRepo.findById(orderId).orElse(null);
    }

    public void saveOrder(CustomerOrder order) {
        order.setOrderDate(LocalDateTime.now());
        order.computePrice();
        orderRepo.save(order);
    }

    public void deleteOrder(CustomerOrder order) {
        orderRepo.delete(order);
    }
}
