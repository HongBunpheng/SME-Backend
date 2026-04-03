package com.wingbank.smeportal.service;

import com.wingbank.smeportal.dto.BusinessDtos;
import com.wingbank.smeportal.exception.ResourceNotFoundException;
import com.wingbank.smeportal.model.Business;
import com.wingbank.smeportal.model.User;
import com.wingbank.smeportal.repository.BusinessRepository;
import com.wingbank.smeportal.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BusinessService {

    private final BusinessRepository businessRepository;
    private final UserRepository userRepository;

    public BusinessDtos.BusinessResponse create(BusinessDtos.CreateBusinessRequest request) {
        Business business = new Business();
        business.setBusinessName(request.businessName());
        business.setBusinessType(request.businessType());
        business.setContactInfo(request.contactInfo());
        if (request.ownerId() != null) {
            business.setOwner(userRepository.findById(request.ownerId())
                    .orElseThrow(() -> new ResourceNotFoundException("Owner not found")));
        }
        return toResponse(businessRepository.save(business));
    }

    public List<BusinessDtos.BusinessResponse> findAll() {
        return businessRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional
    public BusinessDtos.BusinessResponse update(Long businessId, BusinessDtos.UpdateBusinessRequest request) {
        Business business = businessRepository.findById(businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Business not found"));

        business.setBusinessName(request.businessName());
        business.setBusinessType(request.businessType());
        business.setContactInfo(request.contactInfo());

        if (request.ownerId() == null) {
            business.setOwner(null);
        } else {
            User owner = userRepository.findById(request.ownerId())
                    .orElseThrow(() -> new ResourceNotFoundException("Owner not found"));
            business.setOwner(owner);
        }

        return toResponse(businessRepository.save(business));
    }

    public Business getById(Long id) {
        return businessRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Business not found"));
    }

    private BusinessDtos.BusinessResponse toResponse(Business business) {
        return new BusinessDtos.BusinessResponse(
                business.getId(),
                business.getBusinessName(),
                business.getBusinessType(),
                business.getContactInfo(),
                business.getOwner() != null ? business.getOwner().getId() : null
        );
    }
}
