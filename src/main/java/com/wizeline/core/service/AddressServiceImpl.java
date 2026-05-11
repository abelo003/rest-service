package com.wizeline.core.service;

import com.wizeline.core.dto.AddressDto;
import com.wizeline.core.entity.AddressEntity;
import com.wizeline.core.entity.UserProfileEntity;
import com.wizeline.core.mapper.AddressMapper;
import com.wizeline.core.repository.AddressRepository;
import com.wizeline.core.repository.UserProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AddressServiceImpl implements AddressService {

    private final UserProfileRepository userProfileRepository;
    private final AddressRepository addressRepository;
    private final AddressMapper addressMapper;

    public AddressServiceImpl(UserProfileRepository u, AddressRepository a, AddressMapper m) {
        this.userProfileRepository = u;
        this.addressRepository = a;
        this.addressMapper = m;
    }

    @Override
    @Transactional
    public AddressDto addAddressToProfile(Long profileId, AddressDto addressDto) {
        UserProfileEntity userProfile = userProfileRepository.findById(profileId)
                .orElseThrow(() -> new RuntimeException("User profile not found"));

        AddressEntity address = addressMapper.toEntity(addressDto);
        address.setUserProfile(userProfile);

        AddressEntity savedAddress = addressRepository.save(address);
        return addressMapper.toDto(savedAddress);
    }
}
