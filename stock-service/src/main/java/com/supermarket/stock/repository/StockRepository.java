package com.supermarket.stock.repository;

import com.supermarket.stock.entity.Stock;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface StockRepository extends JpaRepository<Stock, Long> {  // <entity, id type>

    // all stock, stable order
    List<Stock> findAllByOrderByIdAsc();

    // ?groceryId=1 filter
    List<Stock> findByGroceryIdOrderByIdAsc(Long groceryId);

    // duplicate check on create
    boolean existsByGroceryIdAndLocationIgnoreCase(Long groceryId, String location);

    // same, but skip self on update
    boolean existsByGroceryIdAndLocationIgnoreCaseAndIdNot(Long groceryId, String location, Long id);


    // Locks this row while reducing stock
    // Two buyers at the same time? 2nd one waits -> no overselling.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Stock s where s.id = :id")
    Optional<Stock> findByIdForUpdate(@Param("id") Long id);


    // lock all rows of one grocery while reducing (2 bills at same time -> 2nd waits)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Stock s where s.groceryId = :groceryId order by s.id")
    List<Stock> findByGroceryIdForUpdate(@Param("groceryId") Long groceryId);

}
