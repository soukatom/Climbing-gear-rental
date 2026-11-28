package cz.cvut.fit.soukatom.service.impl;

import cz.cvut.fit.soukatom.dto.RentalCreateDto;
import cz.cvut.fit.soukatom.dto.RentalDto;
import cz.cvut.fit.soukatom.dto.RentalItemRequestDto;
import cz.cvut.fit.soukatom.dto.RentalUpdateDto;
import cz.cvut.fit.soukatom.dto.mapper.RentalMapper;
import cz.cvut.fit.soukatom.entity.Equipment;
import cz.cvut.fit.soukatom.entity.Rental;
import cz.cvut.fit.soukatom.entity.User;
import cz.cvut.fit.soukatom.exception.EntityNotFoundException;
import cz.cvut.fit.soukatom.exception.IllegalArgumentException;
import cz.cvut.fit.soukatom.exception.IllegalStateException;
import cz.cvut.fit.soukatom.repository.EquipmentRepository;
import cz.cvut.fit.soukatom.repository.RentalRepository;
import cz.cvut.fit.soukatom.repository.UserRepository;
import cz.cvut.fit.soukatom.service.RentalService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class RentalServiceImpl implements RentalService {
    private final UserRepository userRepository;
    private final EquipmentRepository equipmentRepository;
    private final RentalMapper rentalMapper;
    private final RentalRepository rentalRepository;

    public RentalServiceImpl(UserRepository userRepository, EquipmentRepository equipmentRepository, RentalMapper rentalMapper, RentalRepository rentalRepository) {
        this.userRepository = userRepository;
        this.equipmentRepository = equipmentRepository;
        this.rentalMapper = rentalMapper;
        this.rentalRepository = rentalRepository;
    }

    private void validateDateTimeRange(LocalDateTime from, LocalDateTime to) {
        if (from == null || to == null)
            throw new IllegalArgumentException("Date and time cannot be empty");
        if (to.isBefore(from.plusHours(12L)))
            throw new IllegalArgumentException("Minimum rental time must be at least 12 hours");
        if (to.isAfter(from.plusDays(14L)))
            throw new IllegalArgumentException("Maximum rental time cannot exceed 14 days");
    }

    private void ensureNotReturned(Rental rental) {
        if (rental.getReturnDateTime() != null)
            throw new IllegalStateException("Cannot edit closed rental " + rental.getRentalId());
    }

    private Rental findEntityById(Long id) {
        return rentalRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Rental " + id + " not found"));
    }

    @Override
    public RentalDto create(RentalCreateDto rentalCreateDto) {
        validateDateTimeRange(rentalCreateDto.getFromDateTime(), rentalCreateDto.getToDateTime());
        if (rentalCreateDto.getItems() == null || rentalCreateDto.getItems().isEmpty())
            throw new IllegalArgumentException("Rental must contain at least one item");

        User user = userRepository.findById(rentalCreateDto.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("User " + rentalCreateDto.getUserId() + " not found"));
        Rental rental = rentalMapper.toEntity(rentalCreateDto);
        rental.setUser(user);

        LocalDateTime fromBuffered = rental.getFromDateTime().minusHours(1L);
        LocalDateTime toBuffered = rental.getToDateTime().plusHours(1L);

        for (RentalItemRequestDto item : rentalCreateDto.getItems()) {
            if (item.getQuantity() <= 0)
                throw new IllegalArgumentException("Quantity must be greater than 0");
            List<Equipment> available = equipmentRepository.findAvailable(item.getType(), item.getBrand(), fromBuffered, toBuffered);
            List<Equipment> remaining = available.stream()
                    .filter(e -> !rental.getEquipmentList().contains(e))
                    .toList();
            if (remaining.size() < item.getQuantity())
                throw new IllegalStateException("Equipment " + item.getType() + " " + item.getBrand() + " is not available");
            rental.getEquipmentList().addAll(remaining.subList(0, item.getQuantity()));
        }
        return rentalMapper.toDto(rentalRepository.save(rental));
    }

    @Override
    @Transactional(readOnly = true)
    public RentalDto findById(Long rentalId) {
        Rental rental = findEntityById(rentalId);
        return rentalMapper.toDto(rental);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RentalDto> getAll() {
        List<Rental> rentals = rentalRepository.findAll();
        return rentals.stream().map(rentalMapper::toDto).toList();
    }

    @Override
    public RentalDto update(Long rentalId, RentalUpdateDto rentalUpdateDto) {
        Rental rental = findEntityById(rentalId);
        ensureNotReturned(rental);
        validateDateTimeRange(rentalUpdateDto.getFromDateTime(), rentalUpdateDto.getToDateTime());

        LocalDateTime fromBuffered = rentalUpdateDto.getFromDateTime().minusHours(1L);
        LocalDateTime toBuffered = rentalUpdateDto.getToDateTime().plusHours(1L);

        List<Equipment> equipmentToCheck;
        if (rentalUpdateDto.getEquipmentIds() != null) {
            Set<Long> uniqueIds = new HashSet<>(rentalUpdateDto.getEquipmentIds());
            List<Equipment> newEquipment = equipmentRepository.findAllById(uniqueIds);
            if (newEquipment.size() != uniqueIds.size())
                throw new EntityNotFoundException("One or more equipment items not found");
            equipmentToCheck = newEquipment;
        } else {
            equipmentToCheck = rental.getEquipmentList();
        }

        for (Equipment equipment : equipmentToCheck) {
            if (rentalRepository.existsConflictingRental(equipment.getEquipmentId(), rentalId, fromBuffered, toBuffered))
                throw new IllegalStateException("Equipment " + equipment.getEquipmentId() + " is not available in the requested time range");
        }

        rentalMapper.updateEntity(rentalUpdateDto, rental);
        if (rentalUpdateDto.getEquipmentIds() != null) {
            rental.setEquipmentList(new ArrayList<>(equipmentToCheck));
        }

        return rentalMapper.toDto(rentalRepository.save(rental));
    }

    @Override
    public void delete(Long rentalId) {
        rentalRepository.deleteById(rentalId);
    }

    @Override
    public RentalDto addEquipment(Long rentalId, Long equipmentId) {
        Rental rental = findEntityById(rentalId);
        ensureNotReturned(rental);

        Equipment equipment = equipmentRepository.findById(equipmentId)
                .orElseThrow(() -> new EntityNotFoundException("Equipment " + equipmentId + " not found"));

        boolean alreadyInRental = rental.getEquipmentList().stream()
                .anyMatch(e -> e.getEquipmentId().equals(equipmentId));
        if (alreadyInRental)
            throw new IllegalStateException("Equipment " + equipmentId + " is already in rental " + rentalId);

        if (rentalRepository.existsConflictingRental(
                equipmentId, rentalId, rental.getFromDateTime().minusHours(1L), rental.getToDateTime().plusHours(1L)))
            throw new IllegalStateException("Equipment " + equipmentId + " is not available in the rental time range");

        rental.getEquipmentList().add(equipment);
        return rentalMapper.toDto(rentalRepository.save(rental));
    }

    @Override
    public RentalDto removeEquipment(Long rentalId, Long equipmentId) {
        Rental rental = findEntityById(rentalId);
        ensureNotReturned(rental);

        boolean removed = rental.getEquipmentList()
                .removeIf(e -> e.getEquipmentId().equals(equipmentId));
        if (!removed)
            throw new EntityNotFoundException("Equipment " + equipmentId + " not found in rental " + rentalId);
        return rentalMapper.toDto(rentalRepository.save(rental));
    }

    @Override
    @Transactional(readOnly = true)
    public List<RentalDto> getByUserId(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User " + userId + " not found"));
        List<Rental> rentals = rentalRepository.findByUser(user);
        return rentals.stream().map(rentalMapper::toDto).toList();
    }

    @Override
    public RentalDto returnRental(Long rentalId) {
        Rental rental = findEntityById(rentalId);
        ensureNotReturned(rental);
        rental.setReturnDateTime(LocalDateTime.now());
        return rentalMapper.toDto(rentalRepository.save(rental));
    }
}
