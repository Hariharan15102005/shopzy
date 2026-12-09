package com.shopzy.address.service;

import com.shopzy.address.dto.AddressDto;
import com.shopzy.address.dto.AddressRequest;
import com.shopzy.address.entity.Address;
import com.shopzy.address.repository.AddressRepository;
import com.shopzy.exception.ResourceNotFoundException;
import com.shopzy.user.entity.User;
import com.shopzy.user.repository.UserRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AddressService {

    private final AddressRepository addressRepository;
    private final UserRepository userRepository;

    public AddressService(AddressRepository addressRepository, UserRepository userRepository) {
        this.addressRepository = addressRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<AddressDto> listAddresses(Long userId) {
        return addressRepository.findByUserIdOrderByIsDefaultDescUpdatedAtDesc(userId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public AddressDto createAddress(Long userId, AddressRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User account not found"));

        boolean makeDefault = Boolean.TRUE.equals(request.isDefault())
                || addressRepository.findByUserIdOrderByIsDefaultDescUpdatedAtDesc(userId).isEmpty();

        if (makeDefault) {
            addressRepository.clearDefaultForUser(userId);
        }

        Address address = new Address();
        address.setUser(user);
        applyFields(address, request);
        address.setIsDefault(makeDefault);

        return toDto(addressRepository.save(address));
    }

    @Transactional
    public AddressDto updateAddress(Long userId, Long addressId, AddressRequest request) {
        Address address = addressRepository.findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found"));

        if (Boolean.TRUE.equals(request.isDefault())) {
            addressRepository.clearDefaultForUser(userId);
            address.setIsDefault(true);
        } else if (request.isDefault() != null) {
            address.setIsDefault(false);
        }

        applyFields(address, request);
        return toDto(addressRepository.save(address));
    }

    @Transactional
    public AddressDto setDefaultAddress(Long userId, Long addressId) {
        Address address = addressRepository.findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found"));
        addressRepository.clearDefaultForUser(userId);
        address.setIsDefault(true);
        return toDto(addressRepository.save(address));
    }

    @Transactional
    public void deleteAddress(Long userId, Long addressId) {
        Address address = addressRepository.findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found"));
        boolean wasDefault = Boolean.TRUE.equals(address.getIsDefault());
        addressRepository.delete(address);
        addressRepository.flush();

        if (wasDefault) {
            List<Address> remaining = addressRepository.findByUserIdOrderByIsDefaultDescUpdatedAtDesc(userId);
            if (!remaining.isEmpty()) {
                Address nextDefault = remaining.get(0);
                nextDefault.setIsDefault(true);
                addressRepository.save(nextDefault);
            }
        }
    }

    private void applyFields(Address address, AddressRequest req) {
        address.setFullName(req.fullName().trim());
        address.setPhone(req.phone().trim());
        address.setAddressLine1(req.addressLine1().trim());
        address.setAddressLine2(req.addressLine2() != null ? req.addressLine2().trim() : null);
        address.setLandmark(req.landmark() != null ? req.landmark().trim() : null);
        address.setCity(req.city().trim());
        address.setState(req.state().trim());
        address.setPostalCode(req.postalCode().trim());
        address.setCountry("India");
        address.setAddressType(req.addressType() != null ? req.addressType() : "HOME");
    }

    private AddressDto toDto(Address a) {
        return new AddressDto(
                a.getId(),
                a.getFullName(),
                a.getPhone(),
                a.getAddressLine1(),
                a.getAddressLine2(),
                a.getLandmark(),
                a.getCity(),
                a.getState(),
                a.getPostalCode(),
                a.getCountry(),
                a.getAddressType(),
                Boolean.TRUE.equals(a.getIsDefault()),
                a.getUpdatedAt()
        );
    }
}
