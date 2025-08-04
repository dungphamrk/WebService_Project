package ra.project.model.entity;

import lombok.*;
import jakarta.persistence.*;
import ra.project.model.enums.DeletionStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "products")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(length = 255, nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(precision = 10, scale = 2)
    private BigDecimal price;

    private Integer stock;

    @ManyToOne
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(columnDefinition = "BIT default 0")
    private DeletionStatus isDeleted;

    @Column(columnDefinition = "DATE")
    private LocalDate deletedAt;

    @Column(columnDefinition = "DATE")
    private LocalDate createdAt;

    @Column(columnDefinition = "DATE")
    private LocalDate updatedAt;

    @OneToMany(mappedBy = "product")
    private List<CartItem> cartItems;

    @OneToMany(mappedBy = "product")
    private List<OrderItem> orderItems;
}
