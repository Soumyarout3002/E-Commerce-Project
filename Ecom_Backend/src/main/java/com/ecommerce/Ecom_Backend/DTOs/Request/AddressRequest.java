package com.ecommerce.Ecom_Backend.DTOs.Request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class AddressRequest {

        private Long addressId;
        private String street;
        private String building;
        private String city;
        private String state;
        private String country;
        private String pincode;
    }


