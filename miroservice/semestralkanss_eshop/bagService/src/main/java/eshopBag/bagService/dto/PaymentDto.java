package eshopBag.bagService.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentDto (
     Integer id,
     Integer orderId,
     String paymentMethod,
     BigDecimal amount,
     LocalDateTime paidAt,
     String transactionReference
) {}