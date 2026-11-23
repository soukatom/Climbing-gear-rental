package cz.cvut.fit.soukatom.dto.mapper;

import cz.cvut.fit.soukatom.dto.EquipmentCreateDto;
import cz.cvut.fit.soukatom.dto.EquipmentDto;
import cz.cvut.fit.soukatom.dto.EquipmentUpdateDto;
import cz.cvut.fit.soukatom.entity.Equipment;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface EquipmentMapper {
    EquipmentDto toDto(Equipment equipment);
    Equipment toEntity(EquipmentCreateDto equipmentCreateDto);
    Equipment updateEntity(EquipmentUpdateDto equipmentUpdateDto, @MappingTarget Equipment equipment);
}
