package com.supermarket.billing.repository;

import com.supermarket.billing.entity.BillingHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BillingHistoryRepository extends JpaRepository<BillingHistory, Long> {

    // bill history, latest first
    List<BillingHistory> findAllByOrderByIdDesc();
}