package com.supermarket.billing.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record BillResponse(        // the full bill
        Long id,
        String billNo,             // "BILL" + id
        int totalItems,
        BigDecimal totalAmount,
        Instant createdAt,
        List<BillItemResponse> items
) {}
