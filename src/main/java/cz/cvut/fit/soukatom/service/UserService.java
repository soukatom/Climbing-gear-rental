package cz.cvut.fit.soukatom.service;

import cz.cvut.fit.soukatom.dto.UserCreateDto;
import cz.cvut.fit.soukatom.dto.UserDto;
import cz.cvut.fit.soukatom.dto.UserPasswordDto;
import cz.cvut.fit.soukatom.dto.UserUpdateDto;
import cz.cvut.fit.soukatom.exception.EntityAlreadyExistsException;
import cz.cvut.fit.soukatom.exception.EntityNotFoundException;

import java.util.List;

/**
 * Service interface for managing application users.
 */
public interface UserService {

    /**
     * Registers a new customer user with an encoded password.
     *
     * @param user data for creating the new user
     * @return the created user DTO
     * @throws EntityAlreadyExistsException if the email or phone number is already in use
     */
    UserDto create(UserCreateDto user);

    /**
     * Finds a user by their unique identifier.
     *
     * @param userId ID of the user to find
     * @return the found user DTO
     * @throws EntityNotFoundException if no user with the given ID exists
     */
    UserDto findById(Long userId);

    /**
     * Retrieves all registered users.
     *
     * @return list of all users as DTOs
     */
    List<UserDto> getAll();

    /**
     * Updates profile information of an existing user.
     *
     * @param userId ID of the user to update
     * @param user   updated user data
     * @return the updated user DTO
     * @throws EntityNotFoundException      if the user does not exist
     * @throws EntityAlreadyExistsException if the new email or phone is already used by another user
     */
    UserDto update(Long userId, UserUpdateDto user);

    /**
     * Updates the password of an existing user.
     *
     * @param userId ID of the user whose password is being changed
     * @param user   DTO containing the new raw password
     * @throws EntityNotFoundException if the user does not exist
     */
    void updatePassword(Long userId, UserPasswordDto user);

    /**
     * Deletes a user by their unique identifier.
     *
     * @param userId ID of the user to delete
     * @throws EntityNotFoundException if the user does not exist
     */
    void delete(Long userId);
}
