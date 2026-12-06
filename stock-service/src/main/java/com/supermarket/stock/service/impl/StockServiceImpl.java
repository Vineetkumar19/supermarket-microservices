package com.supermarket.stock.service.impl;

import com.supermarket.stock.client.GroceryClient;
import com.supermarket.stock.dto.ReduceStockRequest;
import com.supermarket.stock.dto.StockRequest;
import com.supermarket.stock.dto.StockResponse;
import com.supermarket.stock.entity.Stock;
import com.supermarket.stock.exception.BadRequestException;
import com.supermarket.stock.exception.DuplicateResourceException;
import com.supermarket.stock.exception.InsufficientStockException;
import com.supermarket.stock.exception.ResourceNotFoundException;
import com.supermarket.stock.repository.StockRepository;
import com.supermarket.stock.service.StockService;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor                 // constructor injection for final fields
@Transactional(readOnly = true)
public class StockServiceImpl implements StockService {

    private final StockRepository stockRepository;  // talks to DB
    private final GroceryClient groceryClient;     // talk to grocery-service

    @Override
    public List<StockResponse> getAll(Long groceryId) {
        List<Stock> stocks;
        if (groceryId == null) {
            stocks = stockRepository.findAllByOrderByIdAsc();    // no filter -> all
        } else {
            stocks = stockRepository.findByGroceryIdOrderByIdAsc(groceryId); // only this grocery
        }

        List<StockResponse> responses = new ArrayList<>();
        for (Stock stock : stocks) {
            responses.add(StockResponse.from(stock));   // entity -> response
        }
        return responses;
    }

    @Override
    public StockResponse getById(Long id) {
        return StockResponse.from(findOrThrow(id));
    }

    @Override
    @Transactional
    public StockResponse create(StockRequest request) {
        String location = request.location().strip();
        verifyGroceryExists(request.groceryId());                 // Feign call to grocery-service

        if (stockRepository.existsByGroceryIdAndLocationIgnoreCase(request.groceryId(), location)) {
            throw new DuplicateResourceException("Stock already exists for grocery "
                    + request.groceryId() + " at " + location);
        }

        Stock stock = Stock.builder()
                .groceryId(request.groceryId())
                .location(location)
                .quantity(request.quantity())
                .build();

        Stock saved = stockRepository.saveAndFlush(stock);       // flush -> id + timestamp now
        log.info("Created stock id={} groceryId={}", saved.getId(), saved.getGroceryId());
        return StockResponse.from(saved);
    }

    @Override
    @Transactional
    public StockResponse update(Long id, StockRequest request) {
        Stock stock = findOrThrow(id);
        String location = request.location().strip();

        if (!stock.getGroceryId().equals(request.groceryId())) {
            throw new BadRequestException("groceryId cannot be changed");   // move = delete + create
        }
        if (!stock.getLocation().equalsIgnoreCase(location)
                && stockRepository.existsByGroceryIdAndLocationIgnoreCaseAndIdNot(stock.getGroceryId(), location, id)) {
            throw new DuplicateResourceException("Stock already exists for grocery "
                    + stock.getGroceryId() + " at " + location);
        }

        stock.update(location, request.quantity());   // dirty checking -> auto UPDATE
        stockRepository.flush();
        return StockResponse.from(stock);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        stockRepository.delete(findOrThrow(id));      // hard delete: stock row has no history value
    }

    @Override
    @Transactional
    public StockResponse reduce(Long id, int quantity) {
        if (quantity <= 0) {
            throw new BadRequestException("quantity must be greater than 0");
        }
        Stock stock = stockRepository.findByIdForUpdate(id)          // locks row till commit
                .orElseThrow(() -> new ResourceNotFoundException("Stock", id));

        if (stock.getQuantity() < quantity) {
            throw new InsufficientStockException("Only " + stock.getQuantity()
                    + " left, requested " + quantity);
        }
        stock.reduce(quantity);
        stockRepository.flush();
        log.info("Reduced stock id={} by {} -> {}", id, quantity, stock.getQuantity());
        return StockResponse.from(stock);
    }

    @Override
    @Transactional                     // one item fails -> nothing is reduced (rollback)
    public void reduceByGrocery(List<ReduceStockRequest> items) {
        for (int i = 0; i < items.size(); i++) {
            ReduceStockRequest item = items.get(i);
            Long groceryId = item.groceryId();
            int quantityToReduce = item.quantity();

            if (quantityToReduce <= 0) {
                throw new BadRequestException("quantity must be greater than 0");
            }

            // lock all locations of this grocery
            List<Stock> stocks = stockRepository.findByGroceryIdForUpdate(groceryId);

            // 1. total available in all locations
            int totalAvailable = 0;
            for (int j = 0; j < stocks.size(); j++) {
                totalAvailable = totalAvailable + stocks.get(j).getQuantity();
            }

            // 2. not enough -> 409
            if (totalAvailable < quantityToReduce) {
                throw new InsufficientStockException("Not enough stock for grocery " + groceryId
                        + ": available " + totalAvailable + ", requested " + quantityToReduce);
            }

            // 3. take from each location one by one until done
            int remaining = quantityToReduce;
            for (int j = 0; j < stocks.size(); j++) {
                if (remaining == 0) {
                    break;
                }
                Stock stock = stocks.get(j);

                int takeFromThisRow;
                if (stock.getQuantity() >= remaining) {
                    takeFromThisRow = remaining;             // this location has enough
                } else {
                    takeFromThisRow = stock.getQuantity();   // empty this location, go to next
                }

                stock.reduce(takeFromThisRow);
                remaining = remaining - takeFromThisRow;
            }
            log.info("Reduced grocery {} by {}", groceryId, quantityToReduce);
        }
        stockRepository.flush();
    }

    private Stock findOrThrow(Long id) {
        return stockRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Stock", id));
    }

    private void verifyGroceryExists(Long groceryId) {
        try {
            groceryClient.getById(groceryId);
        } catch (FeignException.NotFound e) {                        // grocery said 404
            throw new ResourceNotFoundException("Grocery", groceryId);
        }
        // grocery down -> FeignException goes to GlobalExceptionHandler -> 503
    }
}
