package stockflow.exception;

import stockflow.order.OrderStatus;

public class OrderNotModifiableException extends RuntimeException {

    public OrderNotModifiableException(OrderStatus status) {
        super("Only DRAFT orders can be modified. Current status: " + status);

    }

}
