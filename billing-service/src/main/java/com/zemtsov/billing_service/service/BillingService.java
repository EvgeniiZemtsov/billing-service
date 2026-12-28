package com.zemtsov.billing_service.service;

import com.zemtsov.billing_service.dto.CreateSubscriberRequest;
import com.zemtsov.billing_service.dto.SubscriberAccountResponse;
import com.zemtsov.billing_service.dto.TopUpRequest;
import com.zemtsov.billing_service.exception.DuplicatePhoneException;
import com.zemtsov.billing_service.exception.SubscriberNotFoundException;
import com.zemtsov.billing_service.repository.BillingRepository;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.ConcurrentHashMap;

@Service
public class BillingService {

    private final BillingRepository repository;

    public BillingService(BillingRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public SubscriberAccountResponse createSubscriber(CreateSubscriberRequest request) {
        try {
            Long newSubscriberId = repository.insertSubscriber(request.fullName(), request.phone());
            repository.insertAccount(newSubscriberId);
            return repository.findBySubscriberId(newSubscriberId).orElseThrow();
        } catch (DuplicateKeyException e) {
            throw new DuplicatePhoneException("Subscriber with phone " + request.phone() + " already exists.");
        }
    }

    @Transactional(readOnly = true)
    public SubscriberAccountResponse getBalance(Long subscriberId) {
        return repository.findBySubscriberId(subscriberId)
                .orElseThrow(() -> new SubscriberNotFoundException("Subscriber with id = " + subscriberId + " doesn't exist."));
    }

    @Transactional
    public SubscriberAccountResponse topUpBalance(Long subscriberId, TopUpRequest request) {
        return repository.addBalance(subscriberId, request.amount())
                .orElseThrow(() -> new SubscriberNotFoundException("Subscriber with id = " + subscriberId + "doesn't exist."));
    }
}
