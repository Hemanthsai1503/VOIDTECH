package com.example.demo.service;

import com.example.demo.entity.Address;
import com.example.demo.entity.User;
import com.example.demo.repository.AddressRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AddressService {

    @Autowired
    private AddressRepository addressRepository;

    // ✅ Add a new address
    public Address addAddress(User user, String street, String city, String state, String country, String zip, boolean isDefault) {
        if (isDefault) {
            addressRepository.findByUser(user).forEach(a -> { a.setDefaultAddress(false); addressRepository.save(a); });
        }
        Address address = new Address(user, street, city, state, country, zip, isDefault);
        return addressRepository.save(address);
    }

    // ✅ Get user's addresses
    public List<Address> getUserAddresses(User user) {
        return addressRepository.findByUser(user);
    }

    // ✅ Delete address
    public void deleteAddress(Long addressId) {
        addressRepository.deleteById(addressId);
    }
}