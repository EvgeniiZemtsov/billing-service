package com.zemtsov.billing_service.controller;

import com.zemtsov.billing_service.dto.CreateSubscriberRequest;
import com.zemtsov.billing_service.dto.SubscriberAccountResponse;
import com.zemtsov.billing_service.dto.TopUpRequest;
import com.zemtsov.billing_service.service.BillingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/subscribers")
public class BillingController {

    private final BillingService service;

    public BillingController(BillingService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SubscriberAccountResponse createSubscriber(@RequestBody @Valid CreateSubscriberRequest request) {
        return service.createSubscriber(request);
    }

    @GetMapping("/{subscriberId}/balance")
    @ResponseStatus(HttpStatus.OK)
    public SubscriberAccountResponse getBalance(@PathVariable Long subscriberId) {
        return service.getBalance(subscriberId);
    }

    @PostMapping("/{subscriberId}/top-up")
    @ResponseStatus(HttpStatus.OK)
    public SubscriberAccountResponse topUpAccount(@PathVariable Long subscriberId, @RequestBody @Valid TopUpRequest request) {
        return service.topUpBalance(subscriberId, request);
    }
}
