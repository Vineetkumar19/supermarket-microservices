package com.supermarket.billing.controller;

import com.supermarket.billing.dto.BillResponse;
import com.supermarket.billing.service.BillingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController                    // HTTP only
@RequestMapping("/api/billing")
@RequiredArgsConstructor
public class BillingController {

    private final BillingService billingService;

    // POST /api/billing/checkout -> create bill from current cart, 201
    @PostMapping("/checkout")
    public ResponseEntity<BillResponse> checkout() {
        BillResponse bill = billingService.checkout();
        return ResponseEntity.status(HttpStatus.CREATED).body(bill);
    }

    // GET /api/billing -> all bills, latest first
    @GetMapping
    public ResponseEntity<List<BillResponse>> getAll() {
        List<BillResponse> bills = billingService.getAll();
        return ResponseEntity.ok(bills);
    }

    // GET /api/billing/5 -> one bill with its items
    @GetMapping("/{id}")
    public ResponseEntity<BillResponse> getById(@PathVariable Long id) {
        BillResponse bill = billingService.getById(id);
        return ResponseEntity.ok(bill);
    }
}