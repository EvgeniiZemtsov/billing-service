package com.zemtsov.billing_service.repository;

import com.zemtsov.billing_service.dto.SubscriberAccountResponse;
import org.jspecify.annotations.NonNull;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Optional;

@Repository
public class BillingRepository {

    private final JdbcClient jdbcClient;

    public BillingRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public Long insertSubscriber(String fullName, String phone) {
        return jdbcClient.sql("INSERT INTO subscribers (full_name, phone) " +
                        "values (:fullName, :phone) " +
                        "RETURNING id ")
                .param("fullName", fullName)
                .param("phone", phone)
                .query(Long.class)
                .single();
    }

    public Long insertAccount(Long subscriberId) {
        return jdbcClient.sql("INSERT INTO accounts(subscriber_id) " +
                "VALUES(:subscriberId) " +
                "RETURNING id ")
                .param("subscriberId", subscriberId)
                .query(Long.class)
                .single();
    }

    public Optional<SubscriberAccountResponse> findBySubscriberId(Long subscriberId) {
        return jdbcClient.sql("SELECT a.id, a.subscriber_id, a.balance, a.currency, a.updated_at, s.full_name, s.phone " +
                "FROM accounts a " +
                "JOIN subscribers s ON a.subscriber_id = s.id " +
                "WHERE s.id = :subscriberId ")
                .param("subscriberId", subscriberId)
                .query(getSubscriberAccountResponseRowMapper())
                .optional();
    }

    public Optional<SubscriberAccountResponse> addBalance(Long subscriberId, BigDecimal amount) {
        return jdbcClient.sql("WITH updated AS (UPDATE accounts SET balance = balance + :amount, updated_at = now() " +
                "WHERE subscriber_id = :subscriberId " +
                "RETURNING id, subscriber_id, balance, currency, updated_at) " +
                "SELECT u.id, u.subscriber_id, u.balance, u.currency, u.updated_at, s.full_name, s.phone " +
                "FROM updated u " +
                "JOIN subscribers s ON u.subscriber_id = s.id")
                .param("subscriberId", subscriberId)
                .param("amount", amount)
                .query(getSubscriberAccountResponseRowMapper())
                .optional();
    }

    private static @NonNull RowMapper<SubscriberAccountResponse> getSubscriberAccountResponseRowMapper() {
        return (rs, rowNum) -> new SubscriberAccountResponse(rs.getLong("subscriber_id"),
                rs.getString("full_name"),
                rs.getString("phone"),
                rs.getLong("id"),
                rs.getBigDecimal("balance"),
                rs.getString("currency"),
                rs.getTimestamp("updated_at").toInstant());
    }
}
