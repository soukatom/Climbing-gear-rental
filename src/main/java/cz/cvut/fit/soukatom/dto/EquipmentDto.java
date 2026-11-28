package cz.cvut.fit.soukatom.dto;

import cz.cvut.fit.soukatom.entity.Equipment;

import java.time.LocalDate;
import java.util.Map;

public class EquipmentDto {
    private Long equipmentId;
    private Equipment.Brand brand;
    private Long inventoryNumber;
    private LocalDate purchaseDate;
    private LocalDate manufactureDate;
    private String condition;
    private Map<String, Object> parameters;
    private Equipment.EquipmentType type;

    public EquipmentDto() {
    }

    public Long getEquipmentId() {
        return equipmentId;
    }

    public void setEquipmentId(Long equipmentId) {
        this.equipmentId = equipmentId;
    }

    public Equipment.Brand getBrand() {
        return brand;
    }

    public void setBrand(Equipment.Brand brand) {
        this.brand = brand;
    }

    public Long getInventoryNumber() {
        return inventoryNumber;
    }

    public void setInventoryNumber(Long inventoryNumber) {
        this.inventoryNumber = inventoryNumber;
    }

    public LocalDate getPurchaseDate() {
        return purchaseDate;
    }

    public void setPurchaseDate(LocalDate purchaseDate) {
        this.purchaseDate = purchaseDate;
    }

    public LocalDate getManufactureDate() {
        return manufactureDate;
    }

    public void setManufactureDate(LocalDate manufactureDate) {
        this.manufactureDate = manufactureDate;
    }

    public String getCondition() {
        return condition;
    }

    public void setCondition(String condition) {
        this.condition = condition;
    }

    public Map<String, Object> getParameters() {
        return parameters;
    }

    public void setParameters(Map<String, Object> parameters) {
        this.parameters = parameters;
    }

    public Equipment.EquipmentType getType() {
        return type;
    }

    public void setType(Equipment.EquipmentType type) {
        this.type = type;
    }
}
