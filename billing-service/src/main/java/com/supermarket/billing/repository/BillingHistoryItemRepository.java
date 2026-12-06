package com.supermarket.billing.repository;

import com.supermarket.billing.entity.BillingHistoryItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BillingHistoryItemRepository extends JpaRepository<BillingHistoryItem, Long> {

    // all lines of one bill
    List<BillingHistoryItem> findByBillingHistoryIdOrderByIdAsc(Long billingHistoryId);
}