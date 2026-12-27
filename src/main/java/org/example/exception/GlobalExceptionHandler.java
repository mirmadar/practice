package org.example.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(OrderNotFoundException.class)
    public ProblemDetail handleOrderNotFound(OrderNotFoundException e) {
        return build(HttpStatus.NOT_FOUND, "Order not found", e);
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ProblemDetail handleUserNotFound(UserNotFoundException e) {
        return build(HttpStatus.NOT_FOUND, "User not found", e);
    }

    @ExceptionHandler(ProductNotFoundException.class)
    public ProblemDetail handleProductNotFound(ProductNotFoundException e) {
        return build(HttpStatus.NOT_FOUND, "Product not found", e);
    }

    @ExceptionHandler(OutOfStockException.class)
    public ProblemDetail handleOutOfStock(OutOfStockException e) {
        return build(HttpStatus.CONFLICT, "Not enough product in stock", e);
    }

    @ExceptionHandler(InvalidQuantityException.class)
    public ProblemDetail handleInvalidQuantity(InvalidQuantityException e) {
        return build(HttpStatus.BAD_REQUEST, "Incorrect quantity", e);
    }

    @ExceptionHandler(OrderAlreadyPaidException.class)
    public ProblemDetail handleOrderAlreadyPaid(OrderAlreadyPaidException e) {
        return build(HttpStatus.CONFLICT, "Order already paid", e);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleMethodArgumentNotValid(MethodArgumentNotValidException e) {
        FieldError error = e.getBindingResult().getFieldErrors().getFirst();

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                error.getDefaultMessage()
        );
        problem.setTitle("Validation failed");
        problem.setProperty("field", error.getField());
        return problem;
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail handlerAccessDenied(AccessDeniedException e) {
        return build(HttpStatus.FORBIDDEN, "Access denied", e);
    }

    private ProblemDetail build(HttpStatus status, String title, Exception e) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, e.getMessage());
        problem.setTitle(title);
        return problem;
    }
}
