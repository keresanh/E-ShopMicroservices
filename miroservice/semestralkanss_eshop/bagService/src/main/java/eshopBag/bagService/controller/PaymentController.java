package eshopBag.bagService.controller;

import eshopBag.bagService.dto.PaymentDto;
import eshopBag.bagService.dto.PaymentRequestDto;
import eshopBag.bagService.dto.mapper.PaymentDtoMapper;
import eshopBag.bagService.model.Payment;
import eshopBag.bagService.security.SecurityUtils;
import eshopBag.bagService.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for managing order payments.
 * Allows for customers to process payments and view payment details.
 */
@RestController
@RequestMapping(value = "/rest/payments")
@PreAuthorize("hasRole('CUSTOMER')")
public class PaymentController {

    private final PaymentService paymentService;
    private final PaymentDtoMapper paymentDtoMapper;

    public PaymentController(PaymentService paymentService, PaymentDtoMapper paymentDtoMapper) {
        this.paymentService = paymentService;
        this.paymentDtoMapper = paymentDtoMapper;
    }

    /**
     * Processes payment for an order.
     *
     * Customer id is taken from the security context, so the customer
     * can pay only for their own order.
     *
     * @param request payment request with order id and payment method
     * @return created payment data
     */
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentDto pay(@Valid @RequestBody PaymentRequestDto request) {
        Integer customerId = SecurityUtils.getCurrentCustomerId();

        return paymentService.processPayment(
                customerId,
                request.orderId(),
                request.paymentMethod()
        );
    }

    /**
     * Returns payment information for a specific order.
     *
     * Customer id is taken from the security context, so the customer
     * can see payment only for their own order.
     *
     * @param orderId id of the order
     * @return payment data for the order
     */
    @GetMapping("/order/{orderId}")
    public PaymentDto getPaymentByOrder(@PathVariable Integer orderId) {
        Integer customerId = SecurityUtils.getCurrentCustomerId();
        return paymentService.getPaymentForOrder(customerId, orderId);
    }
}
