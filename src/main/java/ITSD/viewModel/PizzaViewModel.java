package ITSD.viewModel;

import ITSD.entity.CustomerOrder;
import ITSD.entity.PizzaCrust;
import ITSD.entity.PizzaSize;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class PizzaViewModel {

    @Min(1)
    private int quantity;

    @NotNull
    private PizzaSize pizzaSize;

    @NotNull
    private PizzaCrust pizzaCrust;

    public PizzaViewModel() {
    }

    public PizzaViewModel(CustomerOrder order) {
        this.quantity = order.getQuantity();
        this.pizzaSize = order.getPizzaSize();
        this.pizzaCrust = order.getPizzaCrust();
    }

    public int getQuantity() {return quantity;}
    public void setQuantity(int quantity) {this.quantity = quantity;}

    public PizzaSize getPizzaSize() {return pizzaSize;}
    public void setPizzaSize(PizzaSize pizzaSize) {this.pizzaSize = pizzaSize;}

    public PizzaCrust getPizzaCrust() {return pizzaCrust;}
    public void setPizzaCrust(PizzaCrust pizzaCrust) {this.pizzaCrust = pizzaCrust;}

    @Override
    public String toString() {
        return "vmPizza{" +
                "quantity=" + quantity +
                ", pizzaSize=" + pizzaSize +
                ", pizzaCrust=" + pizzaCrust +
                '}';
    }
}
