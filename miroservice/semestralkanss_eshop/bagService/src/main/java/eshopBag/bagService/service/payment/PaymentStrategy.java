package eshopBag.bagService.service.payment;

import eshopBag.bagService.model.Payment;

import java.math.BigDecimal;

/**
 * Interface representing a payment strategy in the Strategy Pattern.
 * Defines methods for processing payments and calculating final amounts
 * based on specific payment methods.
 */
public interface PaymentStrategy {
    Payment processPayment(BigDecimal baseAmount);

    BigDecimal calculateFinalAmount(BigDecimal baseAmount);
}
