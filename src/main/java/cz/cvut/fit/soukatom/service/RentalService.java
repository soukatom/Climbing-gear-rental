package cz.cvut.fit.soukatom.service;

import cz.cvut.fit.soukatom.dto.RentalCreateDto;
import cz.cvut.fit.soukatom.dto.RentalDto;
import cz.cvut.fit.soukatom.dto.RentalUpdateDto;
import cz.cvut.fit.soukatom.exception.EntityNotFoundException;
import cz.cvut.fit.soukatom.exception.IllegalArgumentException;
import cz.cvut.fit.soukatom.exception.IllegalStateException;

import java.util.List;

/**
 * Service interface for managing equipment rentals and their M:N equipment assignments.
 */
public interface RentalService {

    /**
     * Creates a new rental and automatically assigns available physical equipment items
     * matching the requested types, brands, and quantities within the validated time range.
     *
     * @param rentalCreateDto rental details including time range, user ID, and requested items
     * @return the created rental DTO with assigned equipment
     * @throws IllegalArgumentException if the time range is invalid or items are empty/invalid
     * @throws EntityNotFoundException  if the specified user does not exist
     * @throws IllegalStateException    if there is not enough available equipment for the requested period
     */
    RentalDto create(RentalCreateDto rentalCreateDto);

    /**
     * Finds a rental by its unique identifier.
     *
     * @param rentalId ID of the rental to find
     * @return the found rental DTO
     * @throws EntityNotFoundException if no rental with the given ID exists
     */
    RentalDto findById(Long rentalId);

    /**
     * Retrieves all rentals.
     *
     * @return list of all rentals as DTOs
     */
    List<RentalDto> getAll();

    /**
     * Updates an open rental's time range, notes, and optionally its assigned equipment list.
     *
     * @param rentalId        ID of the rental to update
     * @param rentalUpdateDto updated rental data
     * @return the updated rental DTO
     * @throws EntityNotFoundException  if the rental or any specified equipment item does not exist
     * @throws IllegalArgumentException if the new time range is invalid
     * @throws IllegalStateException    if the rental is already closed or equipment conflicts with another rental
     */
    RentalDto update(Long rentalId, RentalUpdateDto rentalUpdateDto);

    /**
     * Deletes a rental by its unique identifier.
     *
     * @param rentalId ID of the rental to delete
     * @throws EntityNotFoundException if the rental does not exist
     */
    void delete(Long rentalId);

    /**
     * Adds a specific equipment item to an open rental (creates M:N relation).
     *
     * @param rentalId    ID of the rental
     * @param equipmentId ID of the equipment to add
     * @return the updated rental DTO
     * @throws EntityNotFoundException if the rental or equipment does not exist
     * @throws IllegalStateException   if the rental is closed, equipment is already assigned, or it is unavailable
     */
    RentalDto addEquipment(Long rentalId, Long equipmentId);

    /**
     * Removes a specific equipment item from an open rental (removes M:N relation).
     *
     * @param rentalId    ID of the rental
     * @param equipmentId ID of the equipment to remove
     * @return the updated rental DTO
     * @throws EntityNotFoundException if the rental does not exist or the equipment is not part of the rental
     * @throws IllegalStateException   if the rental is already closed
     */
    RentalDto removeEquipment(Long rentalId, Long equipmentId);

    /**
     * Retrieves all rentals belonging to a specific user.
     *
     * @param userId ID of the user
     * @return list of the user's rentals as DTOs
     * @throws EntityNotFoundException if the user does not exist
     */
    List<RentalDto> getByUserId(Long userId);

    /**
     * Marks an active rental as returned by recording the current timestamp, preventing further edits.
     *
     * @param rentalId ID of the rental to close
     * @return the closed rental DTO
     * @throws EntityNotFoundException if the rental does not exist
     * @throws IllegalStateException   if the rental has already been returned
     */
    RentalDto returnRental(Long rentalId);
}
