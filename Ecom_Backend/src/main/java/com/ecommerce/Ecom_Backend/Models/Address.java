package com.ecommerce.Ecom_Backend.Models;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Data
@Table(name ="addresses")
public class Address {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long addressId;
    @NotBlank
    @Size(min = 2,message = "street name atleast 2 character")
    private String street;
    @NotBlank
    @Size(min = 2,message = "building name atleast 2 character")
    private String building;
    @NotBlank
    @Size(min = 2,message = "city name atleast 2 character")
    private String city;
    @NotBlank
    @Size(min = 2,message = "state name atleast 2 character")
    private String state;
    @NotBlank
    @Size(min = 2,message = "country name atleast 2 character")
    private String country;
    @NotBlank
    @Size(min = 5,message = " pincode name atleast 2 character")
    private String pincode;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
}
