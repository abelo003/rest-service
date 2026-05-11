package com.wizeline.core.controller;

import com.wizeline.core.dto.AddressDto;
import com.wizeline.core.service.AddressService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/profiles/{profileId}/addresses")
public class AddressController {

    private final AddressService addressService;

    public AddressController(AddressService addressService) {
        this.addressService = addressService;
    }

    @PostMapping
    public ResponseEntity<AddressDto> addAddress(@PathVariable Long profileId, @RequestBody AddressDto addressDto) {
        AddressDto newAddress = addressService.addAddressToProfile(profileId, addressDto);
        return new ResponseEntity<>(newAddress, HttpStatus.CREATED);
    }
}
