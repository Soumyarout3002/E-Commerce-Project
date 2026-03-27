package com.ecommerce.Ecom_Backend.Eceptions;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.security.SignatureException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {


    private static final Logger logger= LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Map<String,String>mehodArgumentNotValidException(MethodArgumentNotValidException ex ){
        Map<String,String>response= new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(er->{
            String fieldName=((FieldError)er).getField();
            response.put(fieldName,fieldName);
        });
        return response;
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiError>handelMethodNotAllow(HttpRequestMethodNotSupportedException ex, WebRequest request){
        logger.warn("Method not allowed:{}",ex.getMethod());
                return buildResponse(HttpStatus.METHOD_NOT_ALLOWED, ex.getMessage(), request);

    }

    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<ApiError>handelMethodNotAllow(NoHandlerFoundException ex, WebRequest request){
        logger.warn("Not found:{}",ex.getRequestURL());
        return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }
    @ExceptionHandler({IllegalArgumentException.class,
            SignatureException.class,
            ExpiredJwtException.class,
            MalformedJwtException.class,})
    public ResponseEntity<ApiError> HandleJwtError(Exception ex,WebRequest request) {
        logger.warn("Jwt Error {}:",ex.toString(),ex);
        return buildResponse(HttpStatus.UNAUTHORIZED, ex.getMessage(),request);

    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError>handelMethodNotAllow(Exception ex, WebRequest request){
        logger.warn("Internal Error:{}",ex);
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage(), request);
    }

    private ResponseEntity<ApiError>buildResponse(HttpStatus status,String message,WebRequest request){
        ApiError apiError=ApiError.builder()
                .status(status.value())
                .message(message)
                .path(request.getDescription(false))
                .build();
        return new ResponseEntity<>(apiError,status);

    }

}
