package stockflow.order.dto;

import java.math.BigDecimal;

public record OrderItemResponse(
        Long id,
        String barcode,
        String productName,
        int quantity,
        BigDecimal unitPrice) {
}
