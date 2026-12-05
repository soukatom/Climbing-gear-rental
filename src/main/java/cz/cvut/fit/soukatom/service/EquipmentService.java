package cz.cvut.fit.soukatom.service;

import cz.cvut.fit.soukatom.dto.EquipmentCreateDto;
import cz.cvut.fit.soukatom.dto.EquipmentDto;
import cz.cvut.fit.soukatom.dto.EquipmentUpdateDto;
import cz.cvut.fit.soukatom.exception.EntityAlreadyExistsException;
import cz.cvut.fit.soukatom.exception.EntityNotFoundException;

import java.util.List;

/**
 * Service interface for managing climbing equipment inventory.
 */
public interface EquipmentService {

    /**
     * Creates a new piece of climbing equipment.
     *
     * @param equipmentCreateDto data for the new equipment item
     * @return the created equipment DTO
     * @throws EntityAlreadyExistsException if an item with the same inventory number already exists
     */
    EquipmentDto create(EquipmentCreateDto equipmentCreateDto);

    /**
     * Finds an equipment item by its unique identifier.
     *
     * @param equipmentId ID of the equipment to find
     * @return the found equipment DTO
     * @throws EntityNotFoundException if no equipment with the given ID exists
     */
    EquipmentDto findById(Long equipmentId);

    /**
     * Retrieves all equipment items in the inventory.
     *
     * @return list of all equipment DTOs
     */
    List<EquipmentDto> getAll();

    /**
     * Updates an existing equipment item.
     *
     * @param equipmentId        ID of the equipment to update
     * @param equipmentUpdateDto updated equipment data
     * @return the updated equipment DTO
     * @throws EntityNotFoundException      if the equipment does not exist
     * @throws EntityAlreadyExistsException if the new inventory number is already in use
     */
    EquipmentDto update(Long equipmentId, EquipmentUpdateDto equipmentUpdateDto);

    /**
     * Deletes an equipment item by its unique identifier.
     *
     * @param equipmentId ID of the equipment to delete
     * @throws EntityNotFoundException if the equipment does not exist
     */
    void delete(Long equipmentId);
}
