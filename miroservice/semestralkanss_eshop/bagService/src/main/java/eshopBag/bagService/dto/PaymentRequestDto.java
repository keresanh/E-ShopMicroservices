package eshopBag.bagService.dto;

import eshopBag.bagService.model.PaymentMethod;
import jakarta.validation.constraints.NotNull;

public record PaymentRequestDto(

        @NotNull(message = "orderId is required")
        Integer orderId,

        @NotNull(message = "paymentMethod is required")
        PaymentMethod paymentMethod


) {}