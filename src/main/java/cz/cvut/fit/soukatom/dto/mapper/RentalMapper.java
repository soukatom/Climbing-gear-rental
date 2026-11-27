package cz.cvut.fit.soukatom.dto.mapper;

import cz.cvut.fit.soukatom.dto.RentalCreateDto;
import cz.cvut.fit.soukatom.dto.RentalDto;
import cz.cvut.fit.soukatom.dto.RentalUpdateDto;
import cz.cvut.fit.soukatom.entity.Rental;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", uses = {EquipmentMapper.class})
public interface RentalMapper {
    @Mapping(source = "user.userId", target = "userId")
    RentalDto toDto(Rental rental);
    Rental toEntity(RentalCreateDto rentalCreateDto);
    Rental updateEntity(RentalUpdateDto rentalUpdateDto, @MappingTarget Rental rental);
}
