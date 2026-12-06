package com.supermarket.stock.controller;
import com.supermarket.stock.dto.ReduceStockRequest;
import com.supermarket.stock.dto.StockRequest;
import com.supermarket.stock.dto.StockResponse;
import com.supermarket.stock.service.StockService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@RestController
@RequestMapping("/api/stocks")
@RequiredArgsConstructor
public class StockController {

    private final StockService stockService;

    // POST /api/stocks -> 201 Created
    @PostMapping
    public ResponseEntity<StockResponse> create(@Valid @RequestBody StockRequest request) {
        StockResponse created = stockService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // GET /api/stocks
    @GetMapping
    public ResponseEntity<List<StockResponse>> getAll(@RequestParam(required = false) Long groceryId) {
        List<StockResponse> stocks = stockService.getAll(groceryId);
        return ResponseEntity.ok(stocks);
    }

    // GET /api/stocks/5
    @GetMapping("/{id}")
    public ResponseEntity<StockResponse> getById(@PathVariable Long id) {
        StockResponse stock = stockService.getById(id);
        return ResponseEntity.ok(stock);
    }

    // PUT /api/stocks/5 -> change location/quantity
    @PutMapping("/{id}")
    public ResponseEntity<StockResponse> update(@PathVariable Long id, @Valid @RequestBody StockRequest request) {
        StockResponse updated = stockService.update(id, request);
        return ResponseEntity.ok(updated);
    }

    // PUT /api/stocks/reduce -> body: [{groceryId, quantity}], billing uses it
    @PutMapping("/reduce")
    public ResponseEntity<Void> reduceByGrocery(@RequestBody List<ReduceStockRequest> items) {
        stockService.reduceByGrocery(items);
        return ResponseEntity.ok().build();     // 200
    }

    // PATCH /api/stocks/5/reduce?quantity=3 -> on sale
    @PatchMapping("/{id}/reduce")
    public ResponseEntity<StockResponse> reduce(@PathVariable Long id, @RequestParam int quantity) {
        StockResponse reduced = stockService.reduce(id, quantity);
        return ResponseEntity.ok(reduced);
    }

    // DELETE /api/stocks/5 -> 204 No Content
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        stockService.delete(id);
        return ResponseEntity.noContent().build();
    }
}





