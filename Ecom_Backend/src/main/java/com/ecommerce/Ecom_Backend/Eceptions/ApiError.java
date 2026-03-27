package com.ecommerce.Ecom_Backend.Eceptions;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ApiError {

    @Builder.Default
    private LocalDateTime localDateTime=LocalDateTime.now();
    private String message;
    private int status;
    private String path;
}
