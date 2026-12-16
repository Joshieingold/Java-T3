package ITSD.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Date;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
public class CustomerOrder {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private int id;

    @ManyToOne
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    public enum OrderStatus { UNKNOWN, NEW, SUBMITTED, DELIVERED }
    ;
    OrderStatus orderStatus = OrderStatus.NEW;

    public enum OrderType { UNKNOWN, PICKUP, DELIVERY }
    ;
    OrderType orderType = OrderType.PICKUP;

    public enum PaymentType { UNKNOWN, DEBIT, CREDIT, CASH }
    ;
    PaymentType paymentType;

    @Column(nullable = false)
    private LocalDateTime orderDate = LocalDateTime.now();

    private LocalDateTime pickupTime;

    private int quantity;

    @ManyToOne private PizzaSize pizzaSize;

    @ManyToOne private PizzaCrust pizzaCrust;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal priceEach = BigDecimal.ZERO;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal subTotal = BigDecimal.ZERO;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal hst = BigDecimal.ZERO;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal grandTotal = BigDecimal.ZERO;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal tip = BigDecimal.ZERO;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal amountPaid = BigDecimal.ZERO;

    // helper methods

    public boolean canEdit() { return orderStatus == OrderStatus.NEW; }

    public String getDescription() {
        return pizzaSize.getName() + " with " + pizzaCrust.getName();
    }

    public void computePrice() {

        // Set the price
        setPriceEach(pizzaSize.getPrice().add(pizzaCrust.getPrice()));

        setSubTotal(getPriceEach().multiply(BigDecimal.valueOf(getQuantity())));

        setHst(BigDecimal.valueOf(0.15)
                   .multiply(getSubTotal())
                   .setScale(2, RoundingMode.HALF_UP));

        setGrandTotal(this.getSubTotal().add((this.getHst())));
        if (getOrderStatus().equals(OrderStatus.DELIVERED)) {
            setAmountPaid(getGrandTotal().add(getTip()));
        }
    }

    public void computePickupTime() {
        LocalDateTime time = LocalDateTime.now();
        int pizzaTimeInMins = 20 * getQuantity();
        LocalDateTime newPizzaTIME = time.plusMinutes(pizzaTimeInMins);
        if (getTip().equals(BigDecimal.valueOf(0))) {
            // PUNISH
            newPizzaTIME.plusMinutes(20);
        }
        setPickupTime(newPizzaTIME);
    }

    // getters & setters

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }

    public OrderType getOrderType() { return orderType; }
    public void setOrderType(OrderType orderType) {
        this.orderType = orderType;
    }

    public OrderStatus getOrderStatus() { return orderStatus; }
    public void setOrderStatus(OrderStatus status) {
        this.orderStatus = status;
    }

    public PizzaSize getPizzaSize() { return pizzaSize; }
    public void setPizzaSize(PizzaSize pizzaSize) {
        this.pizzaSize = pizzaSize;
    }

    public PizzaCrust getPizzaCrust() { return pizzaCrust; }
    public void setPizzaCrust(PizzaCrust pizzaCrust) {
        this.pizzaCrust = pizzaCrust;
    }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public BigDecimal getPriceEach() { return priceEach; }
    public void setPriceEach(BigDecimal priceEach) {
        this.priceEach = priceEach;
    }

    public BigDecimal getSubTotal() { return subTotal; }
    public void setSubTotal(BigDecimal subTotal) { this.subTotal = subTotal; }

    public BigDecimal getHst() { return hst; }
    public void setHst(BigDecimal hst) { this.hst = hst; }

    public BigDecimal getGrandTotal() { return grandTotal; }
    public void setGrandTotal(BigDecimal grandTotal) {
        this.grandTotal = grandTotal;
    }

    public BigDecimal getTip() { return tip; }
    public void setTip(BigDecimal tip) { this.tip = tip; }

    public BigDecimal getAmountPaid() { return amountPaid; }
    public void setAmountPaid(BigDecimal amountPaid) {
        this.amountPaid = amountPaid;
    }

    public PaymentType getPaymentType() { return paymentType; }
    public void setPaymentType(PaymentType paymentType) {
        this.paymentType = paymentType;
    }

    public LocalDateTime getOrderDate() { return orderDate; }
    public void setOrderDate(LocalDateTime orderDate) {
        this.orderDate = orderDate;
    }

    public LocalDateTime getPickupTime() { return pickupTime; }
    public void setPickupTime(LocalDateTime pickupTime) {
        this.pickupTime = pickupTime;
    }

    @Override
    public String toString() {
        return "CustomerOrder{"
            + "id=" + id + ", customer=" + customer +
            ", status=" + orderStatus + ", orderDate=" + orderDate + '}';
    }
}
