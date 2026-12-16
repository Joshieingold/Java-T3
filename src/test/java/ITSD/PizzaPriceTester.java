package ITSD;

import org.junit.jupiter.api.Test;
import ITSD.entity.CustomerOrder;
import ITSD.entity.PizzaCrust;
import ITSD.entity.PizzaSize;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PizzaPriceTester {

    @Test
    void testPrices() {
        CustomerOrder p1 = new CustomerOrder();
        p1.setPizzaSize(new PizzaSize("Large", BigDecimal.valueOf(12)));
        p1.setPizzaCrust(new PizzaCrust("Chicago Style", BigDecimal.valueOf(4)));
        p1.setQuantity(2);
        p1.computePrice();
        IO.println("Pizza1=" + p1);
        assertEquals(32, p1.getSubTotal().intValue()); // 2*(12+4) = 32

        CustomerOrder p2 = new CustomerOrder();
        p2.setPizzaSize(new PizzaSize("Medium", BigDecimal.valueOf(8)));
        p2.setPizzaCrust(new PizzaCrust("Chicago Style", BigDecimal.valueOf(4)));
        p2.setQuantity(3);
        p2.setTip(BigDecimal.valueOf(10));
        p2.setPaymentType(CustomerOrder.PaymentType.CASH);
        p2.computePrice();
        IO.println("Pizza2=" + p2);
        assertEquals(36, p2.getSubTotal().intValue()); // 3*(8+4) = 36
        assertEquals("5.40", p2.getHst().toString()); // 36 * 0.15 = 5.40
        assertEquals("51.40", p2.getAmountPaid().toString()); // 36 + 5.40 + 10

    }
}
