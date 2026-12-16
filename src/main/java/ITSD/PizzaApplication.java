package ITSD;

import ITSD.entity.*;
import ITSD.repository.CustomerOrderRepo;
import ITSD.repository.CustomerRepo;
import ITSD.repository.PizzaCrustRepo;
import ITSD.repository.PizzaSizeRepo;
import ITSD.service.LoginService;
import ITSD.viewModel.LoginViewModel;
import java.math.BigDecimal;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.core.annotation.Order;

@SpringBootApplication
public class PizzaApplication {

    public static void main(String[] args) {
        SpringApplication.run(PizzaApplication.class, args);
    }

    LoginViewModel daveLovesPizza = new LoginViewModel("Dave", "test");

    void checkUser(LoginService loginService, LoginViewModel vmLogin) {
        if (!loginService.userExists(vmLogin.getUsername())) {
            IO.println("Auto-Add, user=" + vmLogin.getUsername());
            loginService.register(vmLogin);
        }
    }

    @Bean
    @Order(1)
    CommandLineRunner createCustomer(LoginService loginService) {
        return (args) -> {
            checkUser(loginService, LoginService.autoLoginUser);
            // checkUser(loginService, daveLovesPizza);
        };
    }

    @Bean
    @Order(2)
    CommandLineRunner checkPizzaSize(PizzaSizeRepo repo) {
        return (args) -> {
            if (!repo.findAll().isEmpty())
                return;
            ;
            IO.println("Auto-Add PizzaSize");
            repo.save(new PizzaSize("Small", BigDecimal.valueOf(6)));
            repo.save(new PizzaSize("Medium", BigDecimal.valueOf(8)));
            repo.save(new PizzaSize("Large", BigDecimal.valueOf(12)));
            repo.save(new PizzaSize("Extra-Large", BigDecimal.valueOf(16)));
        };
    }

    @Bean
    @Order(2)
    CommandLineRunner checkPizzaCrust(PizzaCrustRepo repo) {
        return (args) -> {
            if (!repo.findAll().isEmpty())
                return;
            IO.println("Auto-Add PizzaCrust");
            repo.save(new PizzaCrust("Original Crust", BigDecimal.ZERO));
            repo.save(new PizzaCrust("Thin Crust", BigDecimal.ZERO));
            repo.save(new PizzaCrust("Handmade Pan", BigDecimal.valueOf(2)));
            repo.save(
                new PizzaCrust("Gluten-Free Crust", BigDecimal.valueOf(2)));
            repo.save(new PizzaCrust("Chicago Style", BigDecimal.valueOf(4)));
        };
    }

    @Bean
    @Order(3)
    CommandLineRunner
    createOrders(CustomerRepo customerRepo, CustomerOrderRepo orderRepo,
                 PizzaSizeRepo sizeRepo, PizzaCrustRepo crustRepo) {
        return (args) -> {
            Customer c = customerRepo.findByCustomerName(
                LoginService.autoLoginUser.getUsername());
            if (c == null)
                return; // customer not found ???
            if (!orderRepo.findByCustomerId(c.getId()).isEmpty())
                return; // orders already exist for this customer

            PizzaBuilder b = new PizzaBuilder(sizeRepo, crustRepo);

            IO.println("creating new pizza order");
            CustomerOrder o1 = new CustomerOrder();
            o1.setCustomer(c);
            o1.setOrderStatus(CustomerOrder.OrderStatus.DELIVERED);
            o1.setPaymentType(CustomerOrder.PaymentType.CASH);
            b.setupPizza(o1, 1, 1, 1);
            o1.computePrice();
            orderRepo.save(o1);

            CustomerOrder o2 = new CustomerOrder();
            o2.setCustomer(c);
            b.setupPizza(o2, 2, 2, 2);
            o2.computePrice();
            orderRepo.save(o2);
        };
    }

    static class PizzaBuilder {
        PizzaSizeRepo sizeRepo;
        PizzaCrustRepo crustRepo;

        public PizzaBuilder(PizzaSizeRepo sizeRepo, PizzaCrustRepo crustRepo) {
            this.sizeRepo = sizeRepo;
            this.crustRepo = crustRepo;
        }

        public void setupPizza(CustomerOrder o, int sizeId, int crustId,
                               int qty) {
            PizzaSize pSize = sizeRepo.findById(sizeId).orElse(null);
            PizzaCrust pCrust = crustRepo.findById(crustId).orElse(null);
            if (pSize == null || pCrust == null)
                return;

            o.setPizzaSize(pSize);
            o.setPizzaCrust(pCrust);
            o.setQuantity(qty);
        }
    }
}
