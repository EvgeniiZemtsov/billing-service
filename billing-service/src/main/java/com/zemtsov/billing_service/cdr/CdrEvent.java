package com.zemtsov.billing_service.cdr;

public record CdrEvent(String callerId, long duration) {
    public static final CdrEvent POISON_PILL = new CdrEvent("POISON", -1);
}
