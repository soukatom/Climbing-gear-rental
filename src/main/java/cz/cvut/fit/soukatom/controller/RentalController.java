package cz.cvut.fit.soukatom.controller;

import cz.cvut.fit.soukatom.dto.RentalCreateDto;
import cz.cvut.fit.soukatom.dto.RentalDto;
import cz.cvut.fit.soukatom.dto.RentalUpdateDto;
import cz.cvut.fit.soukatom.service.RentalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/rentals")
@Tag(name = "Rentals", description = "Endpoints for managing rentals")
public class RentalController {

    private final RentalService rentalService;

    public RentalController(RentalService rentalService) {
        this.rentalService = rentalService;
    }

    @Operation(summary = "Get all rentals")
    @ApiResponse(responseCode = "200", description = "Rentals retrieved")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @GetMapping
    public ResponseEntity<List<RentalDto>> getAll() {
        return ResponseEntity.ok(rentalService.getAll());
    }

    @Operation(summary = "Get rental by ID")
    @ApiResponse(responseCode = "200", description = "Rental found")
    @ApiResponse(responseCode = "404", description = "Rental not found", content = @Content)
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @GetMapping("/{id}")
    public ResponseEntity<RentalDto> getById(@PathVariable(value = "id") Long rentalId) {
        return ResponseEntity.ok(rentalService.findById(rentalId));
    }

    @Operation(summary = "Get rentals by user ID")
    @ApiResponse(responseCode = "200", description = "User rentals retrieved")
    @ApiResponse(responseCode = "404", description = "User not found", content = @Content)
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE') or #userId == principal.id")
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<RentalDto>> getByUserId(@PathVariable(value = "userId") Long userId) {
        return ResponseEntity.ok(rentalService.getByUserId(userId));
    }

    @Operation(summary = "Create new rental")
    @ApiResponse(responseCode = "201", description = "Rental created")
    @ApiResponse(responseCode = "400", description = "Invalid rental data or time range", content = @Content)
    @ApiResponse(responseCode = "404", description = "User not found", content = @Content)
    @ApiResponse(responseCode = "409", description = "Requested equipment not available", content = @Content)
    @PostMapping
    public ResponseEntity<RentalDto> create(@RequestBody RentalCreateDto rentalCreateDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(rentalService.create(rentalCreateDto));
    }

    @Operation(summary = "Update rental")
    @ApiResponse(responseCode = "200", description = "Rental updated")
    @ApiResponse(responseCode = "400", description = "Invalid rental data or time range", content = @Content)
    @ApiResponse(responseCode = "404", description = "Rental or equipment not found", content = @Content)
    @ApiResponse(responseCode = "409", description = "Rental already closed or equipment not available", content = @Content)
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @PutMapping("/{id}")
    public ResponseEntity<RentalDto> update(@PathVariable(value = "id") Long rentalId,
                                            @RequestBody RentalUpdateDto rentalUpdateDto) {
        return ResponseEntity.ok(rentalService.update(rentalId, rentalUpdateDto));
    }

    @Operation(summary = "Delete rental")
    @ApiResponse(responseCode = "204", description = "Rental deleted")
    @ApiResponse(responseCode = "404", description = "Rental not found", content = @Content)
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    public ResponseEntity<Void> delete(@PathVariable(value = "id") Long rentalId) {
        rentalService.delete(rentalId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Add equipment to rental")
    @ApiResponse(responseCode = "200", description = "Equipment added to rental")
    @ApiResponse(responseCode = "404", description = "Rental or equipment not found", content = @Content)
    @ApiResponse(responseCode = "409", description = "Rental already closed, equipment already in rental or not available", content = @Content)
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @PostMapping("/{id}/equipment/{equipmentId}")
    public ResponseEntity<RentalDto> addEquipment(@PathVariable(value = "id") Long rentalId,
                                                  @PathVariable(value = "equipmentId") Long equipmentId) {
        return ResponseEntity.ok(rentalService.addEquipment(rentalId, equipmentId));
    }

    @Operation(summary = "Remove equipment from rental")
    @ApiResponse(responseCode = "200", description = "Equipment removed from rental")
    @ApiResponse(responseCode = "404", description = "Rental or equipment not found in rental", content = @Content)
    @ApiResponse(responseCode = "409", description = "Rental already closed", content = @Content)
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @DeleteMapping("/{id}/equipment/{equipmentId}")
    public ResponseEntity<RentalDto> removeEquipment(@PathVariable(value = "id") Long rentalId,
                                                     @PathVariable(value = "equipmentId") Long equipmentId) {
        return ResponseEntity.ok(rentalService.removeEquipment(rentalId, equipmentId));
    }

    @Operation(summary = "Mark rental as returned")
    @ApiResponse(responseCode = "200", description = "Rental marked as returned")
    @ApiResponse(responseCode = "404", description = "Rental not found", content = @Content)
    @ApiResponse(responseCode = "409", description = "Rental already returned", content = @Content)
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @PatchMapping("/{id}/return")
    public ResponseEntity<RentalDto> returnRental(@PathVariable(value = "id") Long rentalId) {
        return ResponseEntity.ok(rentalService.returnRental(rentalId));
    }
}
