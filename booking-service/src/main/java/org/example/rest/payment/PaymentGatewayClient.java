package org.example.rest.payment;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Random;

/**
 * Wraps the external payment gateway call with Resilience4j circuit breaker and retry.
 *
 * Circuit breaker opens after 50% failure rate in a 10-call sliding window,
 * stays open for 10 s, then moves to HALF_OPEN to probe recovery.
 * Retry attempts up to 3 times with a 500 ms back-off before giving up.
 * Calls exceeding 2 s are counted as slow calls (timeout behaviour).
 *
 * Fallback: marks the payment FAILED so the saga compensation path in
 * PaymentServiceImpl can cancel the booking and release inventory.
 */
@Service
@Slf4j
public class PaymentGatewayClient {

    private static final Random RANDOM = new Random();
    private static final String INSTANCE = "payment-gateway";

    @CircuitBreaker(name = INSTANCE, fallbackMethod = "fallbackProcess")
    @Retry(name = INSTANCE)
    public Payment process(Payment payment) {
        return simulateGatewayCall(payment);
    }

    // Fallback invoked when the circuit is open or all retries are exhausted.
    public Payment fallbackProcess(Payment payment, Exception ex) {
        log.warn("Payment gateway unavailable for paymentId={}; applying fallback. reason={}",
                payment.getId(), ex.getMessage());
        payment.setPaymentStatus(PaymentStatus.FAILED);
        payment.setFailedAt(LocalDateTime.now());
        payment.setFailureReason("Payment gateway unavailable: " + ex.getMessage());
        return payment;
    }

    private Payment simulateGatewayCall(Payment payment) {
        payment.setPaymentIntentId(generatePaymentIntentId());
        payment.setPaymentStatus(PaymentStatus.PROCESSING);
        if (RANDOM.nextDouble() > 0.1) {
            payment.setPaymentStatus(PaymentStatus.SUCCEEDED);
            payment.setProcessedAt(LocalDateTime.now());
            payment.setTransactionId(generateTransactionId());
        } else {
            payment.setPaymentStatus(PaymentStatus.FAILED);
            payment.setFailedAt(LocalDateTime.now());
            payment.setFailureReason("Card declined by issuer");
        }
        return payment;
    }

    private String generateTransactionId() {
        return "TXN-" + String.format("%08d", RANDOM.nextInt(100_000_000));
    }

    private String generatePaymentIntentId() {
        return "PI_" + String.format("%012d", RANDOM.nextInt(1_000_000_000));
    }
}
