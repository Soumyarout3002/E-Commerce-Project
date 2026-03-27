package com.ecommerce.Ecom_Backend.Security.Request;

import com.ecommerce.Ecom_Backend.Models.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SignUpRequest {
    @NotBlank
    private String username;
    @NotBlank
    @Email
    private String email;

    private Set<String>roles;
    @NotBlank
    private String password;
}
