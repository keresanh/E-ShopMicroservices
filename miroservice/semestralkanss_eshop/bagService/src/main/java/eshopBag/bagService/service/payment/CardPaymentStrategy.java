package eshopBag.bagService.service.payment;

import eshopBag.bagService.model.Payment;
import eshopBag.bagService.model.PaymentMethod;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Payment strategy for card payments.
 * Card payment does not add any extra fee to the base amount.
 */
@Component
public class CardPaymentStrategy implements PaymentStrategy {

    /**
     * Creates payment object for card payment.
     *
     * Payment is marked as paid immediately and receives
     * generated transaction reference.
     *
     * @param baseAmount original order amount
     * @return created payment
     */
    @Override
    public Payment processPayment(BigDecimal baseAmount) {
        Payment payment = new Payment();
        payment.setAmount(calculateFinalAmount(baseAmount));
        payment.setPaymentMethod(PaymentMethod.CARD);
        payment.setPaidAt(LocalDateTime.now());
        payment.setTransactionReference("CARD-" + System.currentTimeMillis());
        return payment;
    }

    @Override
    public BigDecimal calculateFinalAmount(BigDecimal baseAmount) {
        return baseAmount;
    }
}
