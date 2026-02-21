package org.example.rest.payments;

import org.springframework.data.domain.*;
import java.math.BigDecimal;

public interface PaymentService {

    PaymentResponseDto createPayment(PaymentRequestDto dto);

    PaymentResponseDto refundPayment(Long paymentId, String reason);

    Page<PaymentResponseDto> getPayments(Long userId, PaymentStatus status, PaymentMethod method, BigDecimal minAmount, BigDecimal maxAmount, Pageable pageable);

    PaymentResponseDto getPaymentById(Long paymentId);
}