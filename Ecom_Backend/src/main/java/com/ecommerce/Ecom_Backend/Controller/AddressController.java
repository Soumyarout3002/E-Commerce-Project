package com.ecommerce.Ecom_Backend.Controller;

import com.ecommerce.Ecom_Backend.DTOs.Request.AddressRequest;
import com.ecommerce.Ecom_Backend.Models.User;
import com.ecommerce.Ecom_Backend.Service.AddressService;
import com.ecommerce.Ecom_Backend.Util.AuthUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RequestMapping("/api/address")
@RestController
public class AddressController {

    private final AuthUtil authUtil;

    private final AddressService addressService;

    @GetMapping
    public ResponseEntity<List<AddressRequest>>getAddresses(){
        List<AddressRequest>addList=addressService.getAllAddress();
        return new ResponseEntity<>(addList,HttpStatus.OK);
    }

    @PostMapping("/add")
    public ResponseEntity<AddressRequest>createaddress(@Valid @RequestBody AddressRequest addressRequest){
        User user=authUtil.loggedInUser();
        AddressRequest savedAdd=addressService.createAddress(addressRequest,user);
        return new ResponseEntity<>(savedAdd,HttpStatus.CREATED);
    }

    @GetMapping("/{addressId}")
    public ResponseEntity<AddressRequest>getAddressesById(@PathVariable Long addressId){
        AddressRequest addList=addressService.getAddressById(addressId);
        return new ResponseEntity<>(addList,HttpStatus.OK);
    }


    @GetMapping("/useradd")
    public ResponseEntity<List<AddressRequest>>getUserAddress(){
        User user=authUtil.loggedInUser();
        List<AddressRequest> getAdd=addressService.getUserAddress(user);
        return new ResponseEntity<>(getAdd,HttpStatus.OK);
    }

    @PutMapping("/update/{addressId}")
    public ResponseEntity<AddressRequest>updateAddress(@PathVariable Long addressId, @RequestBody AddressRequest addressRequest){
        AddressRequest updateAdd=addressService.updateAddress(addressId,addressRequest);
        return new ResponseEntity<>(updateAdd,HttpStatus.OK);
    }
    @DeleteMapping("/{addressId}")
    public ResponseEntity<String>deleteAddress(@PathVariable Long addressId){
         String deleteAdd=addressService.deleteAddress(addressId);
        return new ResponseEntity<>(deleteAdd,HttpStatus.OK);
    }


    }


