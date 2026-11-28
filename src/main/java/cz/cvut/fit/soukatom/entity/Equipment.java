package cz.cvut.fit.soukatom.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Entity
public class Equipment {
    public enum EquipmentType {SHOES, ROPE, BELAY_DEVICE, CARABINER, HARNESS,
        HELMET, QUICKDRAW, FERRATA_SET, CRASH_PAD, CHALK_BAG}
    public enum Brand {PETZL, BLACK_DIAMOND, LA_SPORTIVA, OCUN, SINGING_ROCK,
        TENDON, EDELRID, MAMMUT, SCARPA, BEAL}
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long equipmentId;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Brand brand;
    @Column(nullable = false, unique = true)
    private Long inventoryNumber;
    @Column(nullable = false)
    private LocalDate purchaseDate;
    @Column(nullable = false)
    private LocalDate manufactureDate;
    private String condition;
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Object> parameters;
    @Enumerated(EnumType.STRING)
    private EquipmentType type;
    @ManyToMany(mappedBy = "equipmentList")
    private List<Rental> rentalList;

    public Equipment() {};

    public Long getEquipmentId() {
        return equipmentId;
    }

    public void setEquipmentId(Long equipmentId) {
        this.equipmentId = equipmentId;
    }

    public Brand getBrand() {
        return brand;
    }

    public void setBrand(Brand brand) {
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

    public EquipmentType getType() {
        return type;
    }

    public void setType(EquipmentType type) {
        this.type = type;
    }

    public List<Rental> getRentalList() {
        return rentalList;
    }

    public void setRentalList(List<Rental> rentalList) {
        this.rentalList = rentalList;
    }
}
