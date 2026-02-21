package org.example.rest.payments;

import jakarta.validation.constraints.*;
import org.example.rest.payments.refunds.RelatedType;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class PaymentRequestDto {

    @NotNull
    private Long userId;

    @NotNull
    private RelatedType relatedType;

    @NotNull
    private Long relatedId;

    @Positive
    private BigDecimal amount;

    @NotNull
    private PaymentMethod paymentMethod;

    private List<Map<String, Object>> splitBetweenUsers;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public List<Map<String, Object>> getSplitBetweenUsers() {
        return splitBetweenUsers;
    }

    public void setSplitBetweenUsers(List<Map<String, Object>> splitBetweenUsers) {
        this.splitBetweenUsers = splitBetweenUsers;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public Long getRelatedId() {
        return relatedId;
    }

    public void setRelatedId(Long relatedId) {
        this.relatedId = relatedId;
    }

    public RelatedType getRelatedType() {
        return relatedType;
    }

    public void setRelatedType(RelatedType relatedType) {
        this.relatedType = relatedType;
    }
}