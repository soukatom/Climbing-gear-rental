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
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long equipmentId;
    @Column(nullable = false)
    private String brand;
    @Column(nullable = false, unique = true)
    private Long inventoryNumber;
    @Column(nullable = false)
    private LocalDate purchaseDate;
    @Column(nullable = false)
    private LocalDate manufactureDate;
    private String condition;
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> parameters;
    @Enumerated(EnumType.STRING)
    private EquipmentType type;
    @ManyToMany(mappedBy = "equipmentList")
    private List<Rental> rentalList;

    public Equipment() {};

    public Equipment(String brand, Long inventoryNumber, LocalDate purchaseDate, LocalDate manufactureDate, String condition, Map<String, Object> parameters) {
        this.brand = brand;
        this.inventoryNumber = inventoryNumber;
        this.purchaseDate = purchaseDate;
        this.manufactureDate = manufactureDate;
        this.condition = condition;
        this.parameters = parameters;
    }
}
