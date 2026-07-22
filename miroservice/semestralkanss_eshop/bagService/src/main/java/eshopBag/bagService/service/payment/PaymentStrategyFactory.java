package eshopBag.bagService.service.payment;

import eshopBag.bagService.model.PaymentMethod;
import org.springframework.stereotype.Component;

/**
 * Factory class for selecting payment strategy.
 *
 * This class returns the correct payment strategy according
 * to the selected payment method.
 */
@Component
public class PaymentStrategyFactory {

    private final CardPaymentStrategy card;
    private final BankTransferPaymentStrategy bankTransfer;
    private final CashOnDeliveryPaymentStrategy cod;

    /**
     * Creates payment strategy factory with all available strategies.
     * Spring injects all strategy implementations through constructor.
     *
     * @param card card payment strategy
     * @param bankTransfer bank transfer payment strategy
     * @param cod cash on delivery payment strategy
     */
    public PaymentStrategyFactory(CardPaymentStrategy card, BankTransferPaymentStrategy bankTransfer, CashOnDeliveryPaymentStrategy cod) {
        this.card = card;
        this.bankTransfer = bankTransfer;
        this.cod = cod;
    }

    /**
     * Returns payment strategy for selected payment method.
     *
     * @param method selected payment method
     * @return payment strategy for this method
     */
    public PaymentStrategy getStrategy(PaymentMethod method) {
        return switch (method) {
            case CARD -> card;
            case BANK_TRANSFER -> bankTransfer;
            case CASH_ON_DELIVERY -> cod;
        };
    }
}
