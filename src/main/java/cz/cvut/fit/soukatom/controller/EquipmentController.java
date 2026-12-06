package cz.cvut.fit.soukatom.controller;

import cz.cvut.fit.soukatom.dto.EquipmentCreateDto;
import cz.cvut.fit.soukatom.dto.EquipmentDto;
import cz.cvut.fit.soukatom.dto.EquipmentUpdateDto;
import cz.cvut.fit.soukatom.service.EquipmentService;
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
@RequestMapping("api/equipment")
@Tag(name = "Equipment", description = "Endpoints for managing equipment")
public class EquipmentController {
    private final EquipmentService equipmentService;

    public EquipmentController(EquipmentService equipmentService) {
        this.equipmentService = equipmentService;
    }

    @Operation(summary = "Get all equipment")
    @GetMapping
    public ResponseEntity<List<EquipmentDto>> getAll() {
        return ResponseEntity.ok(equipmentService.getAll());
    }

    @Operation(summary = "Get equipment by ID")
    @ApiResponse(responseCode = "200", description = "Equipment found")
    @ApiResponse(responseCode = "404", description = "Equipment not found", content = @Content)
    @GetMapping("/{id}")
    public ResponseEntity<EquipmentDto> getById(@PathVariable(value = "id") Long id) {
        return ResponseEntity.ok(equipmentService.findById(id));
    }

    @Operation(summary = "Create new equipment")
    @ApiResponse(responseCode = "201", description = "Equipment created")
    @ApiResponse(responseCode = "400", description = "Invalid data", content = @Content)
    @ApiResponse(responseCode = "409", description = "Equipment with this inventory number already exists", content = @Content)
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @PostMapping
    public ResponseEntity<EquipmentDto> create(@RequestBody EquipmentCreateDto equipmentCreateDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(equipmentService.create(equipmentCreateDto));
    }

    @Operation(summary = "Update equipment")
    @ApiResponse(responseCode = "200", description = "Equipment updated")
    @ApiResponse(responseCode = "400", description = "Invalid data", content = @Content)
    @ApiResponse(responseCode = "404", description = "Equipment not found", content = @Content)
    @ApiResponse(responseCode = "409", description = "Equipment with this inventory number already exists", content = @Content)
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @PutMapping("/{id}")
    public ResponseEntity<EquipmentDto> update(@PathVariable(value = "id") Long id, @RequestBody EquipmentUpdateDto equipmentUpdateDto) {
        return ResponseEntity.ok(equipmentService.update(id, equipmentUpdateDto));
    }

    @Operation(summary = "Delete equipment")
    @ApiResponse(responseCode = "204", description = "Equipment deleted")
    @ApiResponse(responseCode = "404", description = "Equipment not found", content = @Content)
    @ApiResponse(responseCode = "409", description = "Equipment is referenced by a rental", content = @Content)
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable(value = "id") Long id) {
        equipmentService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
