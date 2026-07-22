package eshopBag.bagService.service.payment;

import eshopBag.bagService.model.Payment;
import eshopBag.bagService.model.PaymentMethod;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Payment strategy for cash on delivery payments.
 * Cash on delivery adds a fixed fee because payment is completed
 * later during delivery.
 */
@Component
public class CashOnDeliveryPaymentStrategy implements PaymentStrategy {

    /**
     * Fixed fee added to cash on delivery payments.
     */
    private static final BigDecimal COD_FEE = new BigDecimal("2.00");

    /**
     * Creates payment object for cash on delivery.
     *
     * PaidAt is set to null because the customer pays later,
     * not at the moment of order creation.
     *
     * @param baseAmount original order amount
     * @return created payment
     */
    @Override
    public Payment processPayment(BigDecimal baseAmount) {
        Payment payment = new Payment();
        payment.setAmount(calculateFinalAmount(baseAmount));
        payment.setPaymentMethod(PaymentMethod.CASH_ON_DELIVERY);
        payment.setPaidAt(null);
        payment.setTransactionReference("COD-" + System.currentTimeMillis());
        return payment;
    }

    @Override
    public BigDecimal calculateFinalAmount(BigDecimal baseAmount) {
        return baseAmount.add(COD_FEE);
    }
}
