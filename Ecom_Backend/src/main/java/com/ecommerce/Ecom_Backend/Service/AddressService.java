package com.ecommerce.Ecom_Backend.Service;

import com.ecommerce.Ecom_Backend.DTOs.Request.AddressRequest;
import com.ecommerce.Ecom_Backend.Models.User;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface AddressService {
    List<AddressRequest>getAllAddress();
    AddressRequest getAddressById(Long addressId);
    AddressRequest createAddress(AddressRequest addressRequest, User user);
    List<AddressRequest>getUserAddress(User user);
    AddressRequest updateAddress(Long addressId,AddressRequest addressRequest);
    String deleteAddress(Long addressId);

}
