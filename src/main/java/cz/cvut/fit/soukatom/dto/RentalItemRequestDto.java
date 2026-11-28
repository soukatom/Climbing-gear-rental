package cz.cvut.fit.soukatom.dto;

import cz.cvut.fit.soukatom.entity.Equipment;

public class RentalItemRequestDto {
    private Equipment.EquipmentType type;
    private Equipment.Brand brand;
    private int quantity;

    public RentalItemRequestDto() {
    }

    public RentalItemRequestDto(Equipment.EquipmentType type, Equipment.Brand brand, int quantity) {
        this.type = type;
        this.brand = brand;
        this.quantity = quantity;
    }

    public Equipment.EquipmentType getType() {
        return type;
    }

    public void setType(Equipment.EquipmentType type) {
        this.type = type;
    }

    public Equipment.Brand getBrand() {
        return brand;
    }

    public void setBrand(Equipment.Brand brand) {
        this.brand = brand;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}
