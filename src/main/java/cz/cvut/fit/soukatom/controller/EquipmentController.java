package cz.cvut.fit.soukatom.controller;

import cz.cvut.fit.soukatom.dto.EquipmentCreateDto;
import cz.cvut.fit.soukatom.dto.EquipmentDto;
import cz.cvut.fit.soukatom.dto.EquipmentUpdateDto;
import cz.cvut.fit.soukatom.service.EquipmentService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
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

    @GetMapping
    public ResponseEntity<List<EquipmentDto>> getAll() {
        return ResponseEntity.ok(equipmentService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EquipmentDto> getById(@PathVariable(value = "id") Long id) {
        return ResponseEntity.ok(equipmentService.findById(id));
    }

    @PostMapping
    public ResponseEntity<EquipmentDto> create(@RequestBody EquipmentCreateDto equipmentCreateDto) {
        return ResponseEntity.ok(equipmentService.create(equipmentCreateDto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EquipmentDto> update(@PathVariable(value = "id") Long id, @RequestBody EquipmentUpdateDto equipmentUpdateDto) {
        return ResponseEntity.ok(equipmentService.update(id, equipmentUpdateDto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable(value = "id") Long id) {
        equipmentService.delete(id);
        return ResponseEntity.ok().build();
    }
}
