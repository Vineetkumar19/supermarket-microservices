package com.supermarket.billing.service;

import com.supermarket.billing.dto.BillResponse;

import java.util.List;

public interface BillingService {

    BillResponse checkout();    // cart -> bill

    List<BillResponse> getAll();    // history, latest first

    BillResponse getById(Long id);   // one bill with items
}