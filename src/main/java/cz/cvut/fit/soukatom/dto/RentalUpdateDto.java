package cz.cvut.fit.soukatom.dto;

import java.time.LocalDateTime;
import java.util.List;

public class RentalUpdateDto {
    private LocalDateTime fromDateTime;
    private LocalDateTime toDateTime;
    private LocalDateTime returnDateTime;
    private String info;
    private List<Long> equipmentIds;

    public RentalUpdateDto() {
    }

    public RentalUpdateDto(LocalDateTime fromDateTime, LocalDateTime toDateTime,
                           LocalDateTime returnDateTime, String info, List<Long> equipmentIds) {
        this.fromDateTime = fromDateTime;
        this.toDateTime = toDateTime;
        this.returnDateTime = returnDateTime;
        this.info = info;
        this.equipmentIds = equipmentIds;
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

    public List<Long> getEquipmentIds() {
        return equipmentIds;
    }

    public void setEquipmentIds(List<Long> equipmentIds) {
        this.equipmentIds = equipmentIds;
    }
}
