package cz.cvut.fit.soukatom.dto;

import java.time.LocalDateTime;
import java.util.List;

public class RentalDto {
    private Long rentalId;
    private LocalDateTime fromDateTime;
    private LocalDateTime toDateTime;
    private LocalDateTime returnDateTime;
    private String info;
    private Long userId;
    private List<EquipmentDto> equipmentList;

    public RentalDto() {
    }

    public RentalDto(Long rentalId, LocalDateTime fromDateTime, LocalDateTime toDateTime,
                     LocalDateTime returnDateTime, String info, Long userId,
                     List<EquipmentDto> equipmentList) {
        this.rentalId = rentalId;
        this.fromDateTime = fromDateTime;
        this.toDateTime = toDateTime;
        this.returnDateTime = returnDateTime;
        this.info = info;
        this.userId = userId;
        this.equipmentList = equipmentList;
    }

    public Long getRentalId() {
        return rentalId;
    }

    public void setRentalId(Long rentalId) {
        this.rentalId = rentalId;
    }

    public LocalDateTime getFromDateTime() {
        return fromDateTime;
    }

    public void setFromDateTime(LocalDateTime fromDateTime) {
        this.fromDateTime = fromDateTime;
    }

    public LocalDateTime getToDateTime() {
        return toDateTime;
    }

    public void setToDateTime(LocalDateTime toDateTime) {
        this.toDateTime = toDateTime;
    }

    public LocalDateTime getReturnDateTime() {
        return returnDateTime;
    }

    public void setReturnDateTime(LocalDateTime returnDateTime) {
        this.returnDateTime = returnDateTime;
    }

    public String getInfo() {
        return info;
    }

    public void setInfo(String info) {
        this.info = info;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public List<EquipmentDto> getEquipmentList() {
        return equipmentList;
    }

    public void setEquipmentList(List<EquipmentDto> equipmentList) {
        this.equipmentList = equipmentList;
    }
}
