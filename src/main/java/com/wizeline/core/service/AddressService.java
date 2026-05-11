package com.wizeline.core.service;

import com.wizeline.core.dto.AddressDto;

public interface AddressService {
    AddressDto addAddressToProfile(Long profileId, AddressDto addressDto);
}
