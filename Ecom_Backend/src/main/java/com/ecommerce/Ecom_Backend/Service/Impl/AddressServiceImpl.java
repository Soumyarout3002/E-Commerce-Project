package com.ecommerce.Ecom_Backend.Service.Impl;

import com.ecommerce.Ecom_Backend.DTOs.Request.AddressRequest;
import com.ecommerce.Ecom_Backend.Models.Address;
import com.ecommerce.Ecom_Backend.Models.User;
import com.ecommerce.Ecom_Backend.Repository.AddressRepository;
import com.ecommerce.Ecom_Backend.Repository.UserRepository;
import com.ecommerce.Ecom_Backend.Service.AddressService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
@Service
@RequiredArgsConstructor
public class AddressServiceImpl implements AddressService {

    private final UserRepository userRepository;
    private final AddressRepository addressRepository;
    private final ModelMapper modelMapper;
    @Override
    public List<AddressRequest> getAllAddress() {
        List<Address> address=addressRepository.findAll();
        return address.stream().map(ads->modelMapper.map(ads,AddressRequest.class)).toList();
    }

    @Override
    public AddressRequest getAddressById(Long addressId) {
        Address address=addressRepository.findById(addressId)
                .orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND,"Address is found."));
        return modelMapper.map(address,AddressRequest.class);
    }

    @Override
    public AddressRequest createAddress(AddressRequest addressRequest, User user) {
        Address address=modelMapper.map(addressRequest,Address.class);
        address.setUser(user);
        if (user.getAddresses()!=null){
            user.getAddresses().add(address);
        }

        Address savedAddress=addressRepository.save(address);
        return modelMapper.map(savedAddress, AddressRequest.class);
    }

    @Override
    public List<AddressRequest> getUserAddress(User user) {
        List<Address>addresses=user.getAddresses();
        return addresses.stream().map(ads->modelMapper.map(ads, AddressRequest.class)).toList();
    }

    @Override
    public AddressRequest updateAddress(Long addressId, AddressRequest addressRequest) {
        Address address=addressRepository.findById(addressId).orElseThrow(()->new RuntimeException(""));
        address.setCity(addressRequest.getCity());
        address.setPincode(addressRequest.getPincode());
        address.setStreet(addressRequest.getStreet());
        address.setBuilding(addressRequest.getBuilding());
        address.setState(addressRequest.getState());
        address.setCountry(addressRequest.getCountry());
        Address updateaddress=addressRepository.save(address);

        User user=address.getUser();
        user.getAddresses().removeIf(address1 -> address1.getAddressId().equals(addressId));
        user.getAddresses().add(updateaddress);
        userRepository.save(user);

        return modelMapper.map(updateaddress, AddressRequest.class);
    }

    @Override
    public String deleteAddress(Long addressId) {
        Address address=addressRepository.findById(addressId).orElseThrow(()->new RuntimeException(""));

        User user=address.getUser();
        user.getAddresses().removeIf(address1 -> address1.getAddressId().equals(addressId));
        userRepository.save(user);
        addressRepository.delete(address);

        return "Delete Successfully";
    }
}
