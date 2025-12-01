package vn.DrinkOrder.Module_Payment.dto;

import lombok.Data;

@Data
public class PaymentRequest {
    private long amount;
    private String orderDescription;
}
