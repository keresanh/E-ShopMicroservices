package eshopBag.bagService.service;

import eshopBag.bagService.dao.OrderDao;
import eshopBag.bagService.dao.PaymentDao;
import eshopBag.bagService.dto.PaymentDto;
import eshopBag.bagService.dto.mapper.PaymentDtoMapper;
import eshopBag.bagService.exception.ShopNotFoundException;
import eshopBag.bagService.exception.ValidationException;
import eshopBag.bagService.model.Order;
import eshopBag.bagService.model.OrderStatus;
import eshopBag.bagService.model.Payment;
import eshopBag.bagService.model.PaymentMethod;
import eshopBag.bagService.service.payment.PaymentStrategy;
import eshopBag.bagService.service.payment.PaymentStrategyFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service responsible for processing and retrieving payments.
 * It coordinates order verification, applies the selected payment strategy via factory,
 * and manages persistence of payment data.
 */
@Service
public class PaymentService {
    private static final Logger LOG = LoggerFactory.getLogger(PaymentService.class);

    private final PaymentDao paymentDao;
    private final OrderDao orderDao;
    private final PaymentStrategyFactory strategyFactory;
    private final PaymentDtoMapper paymentDtoMapper;

    public PaymentService(PaymentDao paymentDao,
                          OrderDao orderDao,
                          PaymentStrategyFactory strategyFactory,
                          PaymentDtoMapper paymentDtoMapper) {

        this.paymentDao = paymentDao;
        this.orderDao = orderDao;
        this.strategyFactory = strategyFactory;
        this.paymentDtoMapper = paymentDtoMapper;
    }

    /**
     * Processes payment for an order.
     *
     * This method checks input data, verifies that the order exists,
     * belongs to the current customer, has confirmed status and has
     * not been paid yet. after that, the correct payment strategy is used.
     *
     * @param customerId id of the customer who wants to pay
     * @param orderId id of the order
     * @param method selected payment method
     * @return payment data as dto
     */
    @Transactional
    public PaymentDto processPayment(Integer customerId,
                                  Integer orderId,
                                  PaymentMethod method) {

        if (customerId == null) {
            throw new ValidationException("customerId cannot be null");
        }

        if (orderId == null) {
            throw new ValidationException("orderId cannot be null");
        }

        if (method == null) {
            throw new ValidationException("payment method cannot be null");
        }

        Order order = orderDao.find(orderId);

        if (order == null) {
            throw new ShopNotFoundException("Order " + orderId + " not found.");
        }

        if (!order.getCustomerId().equals(customerId)) {
            throw new ValidationException("Order " + orderId + " does not belong to customer " + customerId);
        }

        if (order.getStatus() != OrderStatus.CONFIRMED)
            throw new ValidationException(
                    "Only CONFIRMED orders can be paid.");

        if (paymentDao.findByOrderId(orderId).isPresent()) {
            throw new ValidationException("Order " + orderId + " has already been paid.");
        }

        PaymentStrategy strategy = strategyFactory.getStrategy(method);
        Payment payment = strategy.processPayment(order.getTotalPrice());

        LOG.info("Processing {} payment for order {}. Base: {}, Final: {}",
                method, orderId, order.getTotalPrice(), payment.getAmount());

        payment.setOrder(order);
        paymentDao.persist(payment);

        return paymentDtoMapper.toDto(payment);
    }

    /**
     * Returns payment information for a specific order.
     *
     * This method checks that the order exists and belongs to the current
     * customer. If payment does not exist, not found exception is thrown.
     *
     * @param customerId id of the customer
     * @param orderId id of the order
     * @return payment data as dto
     */
    @Transactional(readOnly = true)
    public PaymentDto getPaymentForOrder(Integer customerId, Integer orderId) {
        if (customerId == null || orderId == null) {
            throw new ValidationException("customerId and orderId must not be null");
        }

        Order order = orderDao.find(orderId);
        if (order == null) {
            throw ShopNotFoundException.create("Order", orderId);
        }
        if (!order.getCustomerId().equals(customerId)) {
            throw new ValidationException(
                    "Order " + orderId + " does not belong to customer " + customerId);
        }

        Payment payment = paymentDao.findByOrderId(orderId)
                .orElseThrow(() -> new ShopNotFoundException(
                        "No payment found for order " + orderId));

        return paymentDtoMapper.toDto(payment);
    }
}