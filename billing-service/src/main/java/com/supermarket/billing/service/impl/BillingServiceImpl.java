package com.supermarket.billing.service.impl;

import com.supermarket.billing.client.CartClient;
import com.supermarket.billing.client.StockClient;
import com.supermarket.billing.dto.BillItemResponse;
import com.supermarket.billing.dto.BillResponse;
import com.supermarket.billing.dto.CartItemResponse;
import com.supermarket.billing.dto.CartResponse;
import com.supermarket.billing.dto.ReduceStockRequest;
import com.supermarket.billing.entity.BillingHistory;
import com.supermarket.billing.entity.BillingHistoryItem;
import com.supermarket.billing.exception.BadRequestException;
import com.supermarket.billing.exception.InsufficientStockException;
import com.supermarket.billing.exception.ResourceNotFoundException;
import com.supermarket.billing.repository.BillingHistoryItemRepository;
import com.supermarket.billing.repository.BillingHistoryRepository;
import com.supermarket.billing.service.BillingService;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BillingServiceImpl implements BillingService {

    private final BillingHistoryRepository billingHistoryRepository;
    private final BillingHistoryItemRepository billingHistoryItemRepository;
    private final CartClient cartClient;
    private final StockClient stockClient;

    @Override
    @Transactional              // bill + items saved together, or not at all
    public BillResponse checkout() {

        // 1. get cart items from cart-service
        CartResponse cart = cartClient.getCart();
        List<CartItemResponse> cartItems = cart.items();
        if (cartItems == null || cartItems.isEmpty()) {
            throw new BadRequestException("Cart is empty, nothing to bill");
        }

        // 2. reduce stock in stock-service (409 -> stop here, nothing saved)
        List<ReduceStockRequest> reduceList = new ArrayList<>();
        for (int i = 0; i < cartItems.size(); i++) {
            CartItemResponse cartItem = cartItems.get(i);
            reduceList.add(new ReduceStockRequest(cartItem.groceryId(), cartItem.quantity()));
        }
        try {
            stockClient.reduceStock(reduceList);
        } catch (FeignException.Conflict e) {
            throw new InsufficientStockException("Not enough stock, checkout stopped");
        }

        // 3a. calculate totals
        int totalItems = 0;
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (int i = 0; i < cartItems.size(); i++) {
            CartItemResponse cartItem = cartItems.get(i);
            totalItems = totalItems + cartItem.quantity();
            totalAmount = totalAmount.add(cartItem.totalPrice());
        }

        // 3b. save bill header first (we need its id for the lines)
        BillingHistory bill = BillingHistory.builder()
                .totalItems(totalItems)
                .totalAmount(totalAmount)
                .build();
        BillingHistory savedBill = billingHistoryRepository.saveAndFlush(bill);

        // 3c. save bill lines with that bill id
        List<BillingHistoryItem> billItems = new ArrayList<>();
        for (int i = 0; i < cartItems.size(); i++) {
            CartItemResponse cartItem = cartItems.get(i);
            BillingHistoryItem billItem = BillingHistoryItem.builder()
                    .billingHistoryId(savedBill.getId())
                    .groceryId(cartItem.groceryId())
                    .groceryName(cartItem.groceryName())      // snapshot
                    .quantity(cartItem.quantity())
                    .unitPrice(cartItem.unitPrice())          // snapshot
                    .build();
            billItems.add(billItem);
        }
        billingHistoryItemRepository.saveAll(billItems);

        // 4. clear cart (if it fails, bill is already saved -> just log)
        try {
            cartClient.clearCart();
        } catch (FeignException e) {
            log.error("Bill {} saved but cart was not cleared: {}", savedBill.getId(), e.getMessage());
        }

        // 5. return the bill
        log.info("Checkout done, bill id={} amount={}", savedBill.getId(), totalAmount);
        return toResponse(savedBill, billItems);
    }

    @Override
    public List<BillResponse> getAll() {
        List<BillingHistory> bills = billingHistoryRepository.findAllByOrderByIdDesc();

        List<BillResponse> responses = new ArrayList<>();
        for (int i = 0; i < bills.size(); i++) {
            BillingHistory bill = bills.get(i);
            List<BillingHistoryItem> items = billingHistoryItemRepository.findByBillingHistoryIdOrderByIdAsc(bill.getId());
            responses.add(toResponse(bill, items));
        }
        return responses;
    }

    @Override
    public BillResponse getById(Long id) {
        Optional<BillingHistory> found = billingHistoryRepository.findById(id);
        if (found.isEmpty()) {
            throw new ResourceNotFoundException("Bill", id);
        }
        BillingHistory bill = found.get();
        List<BillingHistoryItem> items = billingHistoryItemRepository.findByBillingHistoryIdOrderByIdAsc(id);
        return toResponse(bill, items);
    }

    // bill entity + item entities -> one BillResponse
    private BillResponse toResponse(BillingHistory bill, List<BillingHistoryItem> items) {
        List<BillItemResponse> itemResponses = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) {
            itemResponses.add(BillItemResponse.from(items.get(i)));
        }
        return new BillResponse(
                bill.getId(),
                "BILL-" + bill.getId(),
                bill.getTotalItems(),
                bill.getTotalAmount(),
                bill.getCreatedAt(),
                itemResponses
        );
    }
}