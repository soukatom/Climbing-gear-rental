package cz.cvut.fit.soukatom.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.List;

@Entity
public class Rental {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long rentalId;
    @Column(nullable = false)
    private LocalDateTime fromDateTime;
    @Column(nullable = false)
    private LocalDateTime toDateTime;
    private LocalDateTime returnDateTime;
    private String info;
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    @ManyToMany
    @JoinTable(
            name = "rental_equipment",
            joinColumns = @JoinColumn(name = "rental_id"),
            inverseJoinColumns = @JoinColumn(name = "equipment_id")
    )
    private List<Equipment> equipmentList;

    public Rental() {

    }
}
