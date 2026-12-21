package com.zemtsov.billing_service.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record SubscriberAccountResponse(Long subscriberId,
                                        String fullName,
                                        String phone,
                                        Long accountId,
                                        BigDecimal balance,
                                        String currency,
                                        Instant updatedAt) {
}
