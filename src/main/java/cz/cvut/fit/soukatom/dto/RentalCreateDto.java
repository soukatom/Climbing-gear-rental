package cz.cvut.fit.soukatom.dto;

import java.time.LocalDateTime;
import java.util.List;

public class RentalCreateDto {
    private LocalDateTime fromDateTime;
    private LocalDateTime toDateTime;
    private String info;
    private Long userId;
    private List<Long> equipmentIds;

    public RentalCreateDto() {
    }

    public RentalCreateDto(LocalDateTime fromDateTime, LocalDateTime toDateTime,
                           String info, Long userId, List<Long> equipmentIds) {
        this.fromDateTime = fromDateTime;
        this.toDateTime = toDateTime;
        this.info = info;
        this.userId = userId;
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

    public List<Long> getEquipmentIds() {
        return equipmentIds;
    }

    public void setEquipmentIds(List<Long> equipmentIds) {
        this.equipmentIds = equipmentIds;
    }
}
