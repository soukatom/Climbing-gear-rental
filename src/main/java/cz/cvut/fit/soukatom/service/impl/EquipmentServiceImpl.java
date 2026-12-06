package cz.cvut.fit.soukatom.service.impl;

import cz.cvut.fit.soukatom.dto.EquipmentCreateDto;
import cz.cvut.fit.soukatom.dto.EquipmentDto;
import cz.cvut.fit.soukatom.dto.EquipmentUpdateDto;
import cz.cvut.fit.soukatom.dto.mapper.EquipmentMapper;
import cz.cvut.fit.soukatom.entity.Equipment;
import cz.cvut.fit.soukatom.exception.EntityAlreadyExistsException;
import cz.cvut.fit.soukatom.exception.EntityNotFoundException;
import cz.cvut.fit.soukatom.exception.IllegalStateException;
import cz.cvut.fit.soukatom.repository.EquipmentRepository;
import cz.cvut.fit.soukatom.repository.RentalRepository;
import cz.cvut.fit.soukatom.service.EquipmentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EquipmentServiceImpl implements EquipmentService {

    private final EquipmentRepository equipmentRepository;
    private final RentalRepository rentalRepository;
    private final EquipmentMapper equipmentMapper;

    public EquipmentServiceImpl(EquipmentRepository equipmentRepository, RentalRepository rentalRepository, EquipmentMapper equipmentMapper) {
        this.equipmentRepository = equipmentRepository;
        this.rentalRepository = rentalRepository;
        this.equipmentMapper = equipmentMapper;
    }

    private Equipment getEntityById(Long equipmentId) {
        return equipmentRepository.findById(equipmentId)
                .orElseThrow(() -> new EntityNotFoundException("Equipment " + equipmentId + " not found"));
    }

    @Override
    public EquipmentDto create(EquipmentCreateDto equipmentCreateDto) {
        Equipment equipment = equipmentMapper.toEntity(equipmentCreateDto);
        if (equipmentRepository.existsByInventoryNumber(equipment.getInventoryNumber()))
            throw new EntityAlreadyExistsException("Equipment with this inventory number already exists");
        equipmentRepository.save(equipment);
        return equipmentMapper.toDto(equipment);
    }

    @Override
    public EquipmentDto findById(Long equipmentId) {
        Equipment equipment = getEntityById(equipmentId);
        return equipmentMapper.toDto(equipment);
    }

    @Override
    public List<EquipmentDto> getAll() {
        List<Equipment> equipmentList = equipmentRepository.findAll();
        return equipmentList.stream().map(equipmentMapper::toDto).toList();
    }

    @Override
    public EquipmentDto update(Long equipmentId, EquipmentUpdateDto equipmentUpdateDto) {
        Equipment equipment = getEntityById(equipmentId);
        if (!equipment.getInventoryNumber().equals(equipmentUpdateDto.getInventoryNumber()) && equipmentRepository.existsByInventoryNumber(equipmentUpdateDto.getInventoryNumber()))
            throw new EntityAlreadyExistsException("Equipment with this inventory number already exists");
        equipmentMapper.updateEntity(equipmentUpdateDto, equipment);
        equipmentRepository.save(equipment);
        return equipmentMapper.toDto(equipment);
    }

    @Override
    @Transactional
    public void delete(Long equipmentId) {
        Equipment equipment = getEntityById(equipmentId);
        if (rentalRepository.existsByEquipmentList_EquipmentId(equipmentId)) {
            throw new IllegalStateException("Cannot delete equipment that is or has been part of a rental");
        }
        equipmentRepository.delete(equipment);
    }
}
