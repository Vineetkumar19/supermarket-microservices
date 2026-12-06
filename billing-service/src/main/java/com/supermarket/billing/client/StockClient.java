package com.supermarket.billing.client;

import com.supermarket.billing.dto.ReduceStockRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(name = "stock-service", url = "${services.stock.url}")
public interface StockClient {

    @PutMapping("/api/stocks/reduce")
    void reduceStock(@RequestBody List<ReduceStockRequest> items);   // 409 if not enough
}
