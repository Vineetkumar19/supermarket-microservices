package com.supermarket.grocery.repository;

import com.supermarket.grocery.entity.Grocery;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

// Spring Data writes the SQL from method names
public interface GroceryRepository extends JpaRepository<Grocery, Long> {

    List<Grocery> findByActiveTrueOrderByIdAsc();

    List<Grocery> findByActiveTrueAndCategoryIgnoreCaseOrderByIdAsc(String category);

    Optional<Grocery> findByIdAndActiveTrue(Long id);        // deleted = not found

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);   // on update, skip itself
}
