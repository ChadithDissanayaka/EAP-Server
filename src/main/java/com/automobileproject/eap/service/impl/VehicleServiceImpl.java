package com.automobileproject.eap.service.impl;

import com.automobileproject.eap.dto.request.VehicleRequestDTO;
import com.automobileproject.eap.dto.response.VehicleResponseDTO;
import com.automobileproject.eap.entity.User;
import com.automobileproject.eap.entity.Vehicle;
import com.automobileproject.eap.exception.DuplicateEntryException;
import com.automobileproject.eap.exception.EntryNotFoundException;
import com.automobileproject.eap.mapper.VehicleMapper;
import com.automobileproject.eap.repo.UserRepo;
import com.automobileproject.eap.repo.VehicleRepo;
import com.automobileproject.eap.service.VehicleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class VehicleServiceImpl implements VehicleService {

    private final VehicleRepo vehicleRepo;
    private final UserRepo userRepo;
    private final VehicleMapper vehicleMapper;

    @Override
    public VehicleResponseDTO createVehicle(VehicleRequestDTO dto, String ownerEmail) {
        User owner = userRepo.findByEmail(ownerEmail)
                .orElseThrow(() -> new EntryNotFoundException("User not found with email: " + ownerEmail));

        // Check for active vehicle with same license plate
        vehicleRepo.findByLicensePlateIgnoreCaseAndActiveTrue(dto.getLicensePlate())
                .ifPresent(v -> {
                    throw new DuplicateEntryException(
                            "An active vehicle with license plate '" + dto.getLicensePlate() + "' already exists");
                });

        Vehicle vehicle = vehicleMapper.toEntity(dto, owner);
        vehicle.setActive(true);
        Vehicle saved = vehicleRepo.save(vehicle);
        log.info("Vehicle created with ID: {} for owner: {}", saved.getId(), ownerEmail);
        return vehicleMapper.toResponseDTO(saved);
    }

    @Override
    public List<VehicleResponseDTO> getVehiclesByOwner(String ownerEmail) {
        User owner = userRepo.findByEmail(ownerEmail)
                .orElseThrow(() -> new EntryNotFoundException("User not found with email: " + ownerEmail));

        return vehicleRepo.findByOwnerId(owner.getId())
                .stream()
                .filter(Vehicle::isActive)
                .map(vehicleMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public VehicleResponseDTO updateVehicle(UUID vehicleId, VehicleRequestDTO dto, String ownerEmail) {
        User owner = userRepo.findByEmail(ownerEmail)
                .orElseThrow(() -> new EntryNotFoundException("User not found with email: " + ownerEmail));

        Vehicle vehicle = vehicleRepo.findById(vehicleId)
                .orElseThrow(() -> new EntryNotFoundException("Vehicle not found with ID: " + vehicleId));

        if (!vehicle.getOwner().getId().equals(owner.getId())) {
            throw new IllegalArgumentException("You do not have permission to modify this vehicle.");
        }

        // Check for duplicate active license plate if license plate is changing
        if (!vehicle.getLicensePlate().equalsIgnoreCase(dto.getLicensePlate())) {
            vehicleRepo.findByLicensePlateIgnoreCaseAndActiveTrue(dto.getLicensePlate())
                    .ifPresent(v -> {
                        throw new DuplicateEntryException(
                                "An active vehicle with license plate '" + dto.getLicensePlate() + "' already exists");
                    });
        }

        vehicle.setModel(dto.getModel());
        vehicle.setYear(dto.getYear());
        vehicle.setLicensePlate(dto.getLicensePlate());

        Vehicle updated = vehicleRepo.save(vehicle);
        log.info("Vehicle ID: {} updated successfully by owner: {}", updated.getId(), ownerEmail);
        return vehicleMapper.toResponseDTO(updated);
    }

    @Override
    public void deleteVehicle(UUID vehicleId, String ownerEmail) {
        User owner = userRepo.findByEmail(ownerEmail)
                .orElseThrow(() -> new EntryNotFoundException("User not found with email: " + ownerEmail));

        Vehicle vehicle = vehicleRepo.findById(vehicleId)
                .orElseThrow(() -> new EntryNotFoundException("Vehicle not found with ID: " + vehicleId));

        if (!vehicle.getOwner().getId().equals(owner.getId())) {
            throw new IllegalArgumentException("You do not have permission to delete this vehicle.");
        }

        // Soft delete vehicle by marking active = false
        // This retains past service history, quotes, and appointments intact without corrupting historical records!
        vehicle.setActive(false);
        vehicleRepo.save(vehicle);
        log.info("Vehicle ID: {} soft-deleted (disabled) for owner: {}", vehicleId, ownerEmail);
    }
}
