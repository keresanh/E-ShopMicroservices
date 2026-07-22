package eshopBag.bagService.service.payment;

import eshopBag.bagService.model.Payment;
import eshopBag.bagService.model.PaymentMethod;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Payment strategy for bank transfer payments.
 * Bank transfer payment adds a fixed bank fee to the base amount.
 */
@Component
public class BankTransferPaymentStrategy implements PaymentStrategy {

    /**
     * Fixed fee added to bank transfer payments.
     */
    private static final BigDecimal BANK_FEE = new BigDecimal("0.50");

    /**
     * Creates payment object for bank transfer.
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
        payment.setPaymentMethod(PaymentMethod.BANK_TRANSFER);
        payment.setPaidAt(LocalDateTime.now());
        payment.setTransactionReference("BANK-" + System.currentTimeMillis());
        return payment;
    }

    @Override
    public BigDecimal calculateFinalAmount(BigDecimal baseAmount) {
        return baseAmount.add(BANK_FEE);
    }
}
