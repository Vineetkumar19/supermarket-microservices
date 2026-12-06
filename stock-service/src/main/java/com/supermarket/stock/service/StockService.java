package com.supermarket.stock.service;
import com.supermarket.stock.dto.ReduceStockRequest;
import com.supermarket.stock.dto.StockRequest;
import com.supermarket.stock.dto.StockResponse;

import java.util.List;

public interface StockService {

    List<StockResponse> getAll(Long groceryId);
    StockResponse getById(Long id);
    StockResponse create(StockRequest request);
    void delete(Long id);
    StockResponse update(Long id, StockRequest request);  //change location/quantity
    StockResponse reduce(Long id, int quantity);   // called on sale
    void reduceByGrocery(List<ReduceStockRequest> items);   // billing calls this at checkout

}
