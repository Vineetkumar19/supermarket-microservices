package com.supermarket.grocery.service.impl;

import com.supermarket.grocery.dto.GroceryRequest;
import com.supermarket.grocery.dto.GroceryResponse;
import com.supermarket.grocery.entity.Grocery;
import com.supermarket.grocery.exception.DuplicateResourceException;
import com.supermarket.grocery.exception.ResourceNotFoundException;
import com.supermarket.grocery.repository.GroceryRepository;
import com.supermarket.grocery.service.GroceryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)                         // default for reads; writes override
public class GroceryServiceImpl implements GroceryService {

    private final GroceryRepository groceryRepository;      // constructor injection via Lombok

    @Override
    public List<GroceryResponse> getAll(String category) {
        List<Grocery> groceries;
        if (StringUtils.hasText(category)) {
            groceries = groceryRepository.findByActiveTrueAndCategoryIgnoreCaseOrderByIdAsc(category.strip());
        } else {
            groceries = groceryRepository.findByActiveTrueOrderByIdAsc();
        }

        List<GroceryResponse> responses = new ArrayList<>();
        for (int i = 0; i < groceries.size(); i++) {
            Grocery grocery = groceries.get(i);
            GroceryResponse response = GroceryResponse.from(grocery);   // entity -> response
            responses.add(response);
        }
        return responses;
    }

    @Override
    public GroceryResponse getById(Long id) {
        return GroceryResponse.from(findActiveOrThrow(id));
    }

    @Override
    @Transactional
    public GroceryResponse create(GroceryRequest request) {
        String name = request.name().strip();               // " Milk " = "Milk"
        if (groceryRepository.existsByNameIgnoreCase(name)) {
            throw new DuplicateResourceException("Grocery with name '" + name + "' already exists");
        }
        Grocery grocery = Grocery.builder()
                .name(name)
                .category(request.category().strip())
                .price(request.price())
                .unit(request.unit())
                .build();
        Grocery saved = groceryRepository.saveAndFlush(grocery);   // flush now so DB errors surface here
        log.info("Created grocery id={} name={}", saved.getId(), saved.getName());
        return GroceryResponse.from(saved);
    }

    @Override
    @Transactional
    public GroceryResponse update(Long id, GroceryRequest request) {
        Grocery grocery = findActiveOrThrow(id);
        String name = request.name().strip();
        if (groceryRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new DuplicateResourceException("Grocery with name '" + name + "' already exists");
        }
        grocery.update(name, request.category().strip(), request.price(), request.unit());   // dirty checking, no save()
        groceryRepository.flush();
        log.info("Updated grocery id={}", id);
        return GroceryResponse.from(grocery);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        findActiveOrThrow(id).deactivate();      // soft delete: row stays, is_active = false
        log.info("Soft-deleted grocery id={}", id);
    }

    private Grocery findActiveOrThrow(Long id) {
        Optional<Grocery> grocery = groceryRepository.findByIdAndActiveTrue(id);
        if (grocery.isEmpty()) {
            throw new ResourceNotFoundException("Grocery", id);
        }
        return grocery.get();
    }
}
