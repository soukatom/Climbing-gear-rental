package cz.cvut.fit.soukatom.service;

import cz.cvut.fit.soukatom.dto.RentalCreateDto;
import cz.cvut.fit.soukatom.dto.RentalDto;
import cz.cvut.fit.soukatom.dto.RentalUpdateDto;

import java.util.List;

public interface RentalService {
    RentalDto create(RentalCreateDto rentalCreateDto);
    RentalDto findById(Long rentalId);
    List<RentalDto> getAll();
    RentalDto update(Long rentalId, RentalUpdateDto rentalUpdateDto);
    void delete(Long rentalId);
    RentalDto addEquipment(Long rentalId, Long equipmentId);
    RentalDto removeEquipment(Long rentalId, Long equipmentId);
    List<RentalDto> getByUserId(Long userId);
    RentalDto returnRental(Long rentalId);
}
