package com.wizeline.core.service;

import com.wizeline.core.dto.PaymentMethodDto;
import com.wizeline.core.entity.PaymentMethodEntity;
import com.wizeline.core.entity.UserProfileEntity;
import com.wizeline.core.mapper.PaymentMethodMapper;
import com.wizeline.core.repository.PaymentMethodRepository;
import com.wizeline.core.repository.UserProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentMethodServiceImpl implements PaymentMethodService {

    private final UserProfileRepository userProfileRepository;
    private final PaymentMethodRepository paymentMethodRepository;
    private final PaymentMethodMapper paymentMethodMapper;

    public PaymentMethodServiceImpl(UserProfileRepository u, PaymentMethodRepository p, PaymentMethodMapper m) {
        this.userProfileRepository = u;
        this.paymentMethodRepository = p;
        this.paymentMethodMapper = m;
    }

    @Override
    @Transactional
    public PaymentMethodDto addPaymentMethodToProfile(Long profileId, PaymentMethodDto paymentMethodDto) {
        UserProfileEntity userProfile = userProfileRepository.findById(profileId)
                .orElseThrow(() -> new RuntimeException("User profile not found"));

        PaymentMethodEntity paymentMethod = paymentMethodMapper.toEntity(paymentMethodDto);
        paymentMethod.setUserProfile(userProfile);

        PaymentMethodEntity savedPaymentMethod = paymentMethodRepository.save(paymentMethod);
        return paymentMethodMapper.toDto(savedPaymentMethod);
    }
}
