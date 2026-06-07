package com.cropdeal.farmer.service;

import com.cropdeal.farmer.client.AuthClient;
import com.cropdeal.farmer.dto.FarmerRequestDTO;
import com.cropdeal.farmer.dto.FarmerResponseDTO;
import com.cropdeal.farmer.model.Farmer;
import com.cropdeal.farmer.repository.FarmerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class FarmerService {

    private final FarmerRepository repository;
    private final AuthClient authClient;

    public FarmerService(FarmerRepository repository, AuthClient authClient) {
        this.repository = repository;
        this.authClient = authClient;
    }

    @Transactional
    public FarmerResponseDTO createFarmer(FarmerRequestDTO dto) {
        if (repository.findByEmail(dto.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Farmer profile already exists for: " + dto.getEmail());
        }

        // Fetch email and password from auth-service
        Map<String, Object> authUser = authClient.getUserByEmail(dto.getEmail());

        Farmer farmer = new Farmer();
        farmer.setEmail((String) authUser.get("email"));
        farmer.setPassword((String) authUser.get("password")); // already BCrypt encoded
        farmer.setName(dto.getName());
        farmer.setPhone(dto.getPhone());
        farmer.setLocation(dto.getLocation());
        farmer.setCropType(dto.getCropType());
        farmer.setAccountNumber(dto.getAccountNumber());
        return toResponse(repository.save(farmer));
    }

    public List<FarmerResponseDTO> getAllFarmers() {
        return repository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    public FarmerResponseDTO getFarmerById(Long id) {
        return toResponse(repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Farmer not found with id: " + id)));
    }

    @Transactional
    public FarmerResponseDTO updateFarmer(Long id, FarmerRequestDTO dto) {
        Farmer existing = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Farmer not found with id: " + id));
        existing.setName(dto.getName());
        existing.setPhone(dto.getPhone());
        existing.setLocation(dto.getLocation());
        existing.setCropType(dto.getCropType());
        existing.setAccountNumber(dto.getAccountNumber());
        return toResponse(repository.save(existing));
    }

    private FarmerResponseDTO toResponse(Farmer f) {
        return new FarmerResponseDTO(f.getId(), f.getName(), f.getEmail(),
                f.getPhone(), f.getLocation(), f.getCropType(), f.getAccountNumber(), f.isActive());
    }
}
