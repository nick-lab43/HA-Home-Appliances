package com.ha.api.product;

import org.springframework.http.HttpStatus;
import com.ha.api.order.InvalidOrderException;
import com.ha.api.order.InsufficientStockException;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(ProductNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, Object> handleProductNotFound(ProductNotFoundException exception) {
        return Map.of(
                "timestamp", OffsetDateTime.now().toString(),
                "status", 404,
                "error", "Not Found",
                "message", exception.getMessage()
        );
    }
    @ExceptionHandler({InvalidOrderException.class, InsufficientStockException.class})
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, Object> handleOrderConflict(RuntimeException exception) {
        return Map.of(
                "timestamp", OffsetDateTime.now().toString(),
                "status", 409,
                "error", "Order conflict",
                "message", exception.getMessage()
        );
    }
}
