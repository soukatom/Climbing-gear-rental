package cz.cvut.fit.soukatom.service;

import cz.cvut.fit.soukatom.dto.EquipmentCreateDto;
import cz.cvut.fit.soukatom.dto.EquipmentDto;
import cz.cvut.fit.soukatom.dto.EquipmentUpdateDto;

import java.util.List;

public interface EquipmentService {
    EquipmentDto create(EquipmentCreateDto equipmentCreateDto);
    EquipmentDto findById(Long equipmentId);
    List<EquipmentDto> getAll();
    EquipmentDto update(Long equipmentId, EquipmentUpdateDto equipmentUpdateDto);
    void delete(Long equipmentId);

}
