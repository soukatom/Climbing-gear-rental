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

    @GetMapping
    public ResponseEntity<List<RentalDto>> getAll() {
        return ResponseEntity.ok(rentalService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<RentalDto> getById(@PathVariable(value = "id") Long rentalId) {
        return ResponseEntity.ok(rentalService.findById(rentalId));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<RentalDto>> getByUserId(@PathVariable(value = "userId") Long userId) {
        return ResponseEntity.ok(rentalService.getByUserId(userId));
    }

    @PostMapping
    public ResponseEntity<RentalDto> create(@RequestBody RentalCreateDto rentalCreateDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(rentalService.create(rentalCreateDto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<RentalDto> update(@PathVariable(value = "id") Long rentalId,
                                            @RequestBody RentalUpdateDto rentalUpdateDto) {
        return ResponseEntity.ok(rentalService.update(rentalId, rentalUpdateDto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable(value = "id") Long rentalId) {
        rentalService.delete(rentalId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/equipment/{equipmentId}")
    public ResponseEntity<RentalDto> addEquipment(@PathVariable(value = "id") Long rentalId,
                                                  @PathVariable(value = "equipmentId") Long equipmentId) {
        return ResponseEntity.ok(rentalService.addEquipment(rentalId, equipmentId));
    }

    @DeleteMapping("/{id}/equipment/{equipmentId}")
    public ResponseEntity<RentalDto> removeEquipment(@PathVariable(value = "id") Long rentalId,
                                                     @PathVariable(value = "equipmentId") Long equipmentId) {
        return ResponseEntity.ok(rentalService.removeEquipment(rentalId, equipmentId));
    }

    @PatchMapping("/{id}/return")
    public ResponseEntity<RentalDto> returnRental(@PathVariable(value = "id") Long rentalId) {
        return ResponseEntity.ok(rentalService.returnRental(rentalId));
    }
}
