package ITSD.controller;

import ITSD.entity.*;
import ITSD.entity.CustomerOrder.OrderStatus;
import ITSD.entity.CustomerOrder.OrderType;
import ITSD.entity.CustomerOrder.PaymentType;
import ITSD.service.LoginService;
import ITSD.service.PizzaService;
import ITSD.viewModel.PizzaViewModel;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/order")
public class OrderController {

    LoginService loginService;
    PizzaService pizzaService;

    public OrderController(LoginService loginService,
                           PizzaService pizzaService) {
        this.loginService = loginService;
        this.pizzaService = pizzaService;
    }

    // helper methods

    void dumpModelAttributes(Model model) {
        IO.println("Model dump:");
        for (Map.Entry<String, Object> entry : model.asMap().entrySet())
            IO.println("  " + entry.getKey() + " = " + entry.getValue());
    }

    private CustomerOrder findOrder(Model model, int orderId) throws Exception {
        CustomerOrder order = pizzaService.getOrder(orderId);
        if (order == null)
            throw new Exception("Order ID not found");
        if (!Objects.equals(order.getCustomer().getId(),
                            loginService.getCustomer().getId())) {
            throw new Exception("User does not own this order");
        }
        model.addAttribute("order", order);
        return order;
    }

    private CustomerOrder findOrderEdit(Model model, int orderId)
        throws Exception {
        CustomerOrder order = findOrder(model, orderId);
        if (!order.canEdit()) {

            throw new Exception("This order is unable to edited");
        }
        return order;
    }

    private void addSizeAndCrust(Model model) {
        model.addAttribute("PizzaSizes", pizzaService.getPizzaSizes());
        model.addAttribute("PizzaCrusts", pizzaService.getPizzaCrusts());
    }

    private void addOrderAndPaymentTypes(Model model) {
        List<CustomerOrder.OrderType> oTypes =
            new ArrayList<>(Arrays.asList(CustomerOrder.OrderType.values()));
        oTypes.remove(CustomerOrder.OrderType.UNKNOWN);
        model.addAttribute("OrderTypes", oTypes);

        List<CustomerOrder.PaymentType> pTypes =
            new ArrayList<>(Arrays.asList(CustomerOrder.PaymentType.values()));
        pTypes.remove(CustomerOrder.PaymentType.UNKNOWN);
        model.addAttribute("PaymentTypes", pTypes);
    }

    // request handler methods

    @GetMapping("/history")
    public String orderHistoryGet(Model model) {
        Customer c = loginService.getCustomer();
        List<CustomerOrder> orders = pizzaService.getOrders(c);
        IO.println("#orders = " + orders.size());
        model.addAttribute("orders", orders);
        return "order/history";
    }

    @GetMapping("/{orderId}")
    public String orderViewGet(Model model, @PathVariable int orderId)
        throws Exception {
        CustomerOrder order = findOrder(model, orderId);
        IO.println("View order = " + order);
        return "order/view";
    }

    @GetMapping("/create")
    public String orderCreateGet(Model model) {
        CustomerOrder order = new CustomerOrder();
        addSizeAndCrust(model);
        model.addAttribute("order", order);
        model.addAttribute("vmPizza", new PizzaViewModel(order));
        return "order/edit";
    }

    @GetMapping("/{orderId}/edit")
    public String orderEditGet(Model model, @PathVariable int orderId)
        throws Exception {
        CustomerOrder order = findOrderEdit(model, orderId);
        IO.println("Edit order = " + order);
        addSizeAndCrust(model);
        model.addAttribute("vmPizza", new PizzaViewModel(order));
        return "order/edit";
    }

    @PostMapping({"/{orderId}/edit", "/create"})
    public String orderEditPost(Model model,
                                @PathVariable(required = false) Integer orderId,
                                @Valid @ModelAttribute("vmPizza")
                                PizzaViewModel vmPizza, BindingResult result)
        throws Exception {

        IO.println("edit order POST, " + vmPizza);
        // NOTE: idk what you want me to validate.
        if (vmPizza.getQuantity() < 0) {
            return "redirect:/";
        }
        CustomerOrder foundOrder = new CustomerOrder();
        foundOrder.setCustomer(loginService.getCustomer());
        if (orderId != null) {

            foundOrder = pizzaService.getOrder(orderId);
        }

        if (result.hasErrors()) {
            IO.println("  *** not valid");
            for (ObjectError error : result.getAllErrors())
                IO.println("  " + error);
            addSizeAndCrust(model);
            model.addAttribute("order", foundOrder);
            //            dumpModelAttributes(model);
            return "order/edit";
        }

        foundOrder.setQuantity(vmPizza.getQuantity());
        foundOrder.setPizzaSize(vmPizza.getPizzaSize());
        foundOrder.setPizzaCrust(vmPizza.getPizzaCrust());

        pizzaService.saveOrder(foundOrder);

        // re-direct is required to change URL in address bar
        return "redirect:/order/" + foundOrder.getId() + "/edit";
    }

    // here we are doing DELETE without confirmation,
    // so it happens on GET, rather than POST
    //
    @GetMapping("/{id}/delete")
    public String pizzaDelete(Model model, @PathVariable("id") int orderId)
        throws Exception {
        CustomerOrder order = findOrderEdit(model, orderId);
        pizzaService.deleteOrder(order);
        return "redirect:/";
    }

    @GetMapping("/{id}/confirm")
    public String confirmGet(Model model, @PathVariable("id") int orderId)
        throws Exception {
        CustomerOrder order = findOrderEdit(model, orderId);
        model.addAttribute("order", order);
        addOrderAndPaymentTypes(model);
        return "order/confirm";
    }

    @PostMapping("/{id}/confirm")
    public String confirmPost(Model model,
                              @Valid @ModelAttribute("order")
                              CustomerOrder order, BindingResult result)
        throws Exception {

        IO.println("confirm POST, order=" + order);
        if (order.getTip().compareTo(BigDecimal.valueOf(0)) < 0) {
            return "order/confirm";
        }
        if (order.getPaymentType().equals(PaymentType.CASH)) {
            if (order.getOrderType().equals(OrderType.DELIVERY)) {
                return "order/confirm";
            }
        }

        if (result.hasErrors()) {
            IO.println("  not valid");
            for (ObjectError error : result.getAllErrors())
                IO.println("  " + error);
            addOrderAndPaymentTypes(model);
            //            dumpModelAttributes(model);
            return "order/confirm";
        }

        CustomerOrder foundOrder = pizzaService.getOrder(order.getId());

        foundOrder.setTip(order.getTip());
        foundOrder.setPaymentType(order.getPaymentType());
        foundOrder.setOrderType(order.getOrderType());

        foundOrder.setOrderStatus(OrderStatus.SUBMITTED);
        foundOrder.computePickupTime();
        pizzaService.saveOrder(foundOrder);
        // set the order status
        // complete CustomerOrder.computePickupTime()
        model.addAttribute("order", foundOrder);
        return "order/view";
    }
}
