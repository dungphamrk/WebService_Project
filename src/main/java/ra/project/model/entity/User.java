package ra.project.model.entity;

import lombok.*;
import jakarta.persistence.*;
import ra.project.model.enums.DeletionStatus;
import ra.project.model.enums.LoginState;
import ra.project.model.enums.UserStatus;
import ra.project.model.enums.VerificationStatus;

import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(length = 100, unique = true, nullable = false)
    private String username;

    @Column(length = 255, unique = true, nullable = false)
    private String email;

    @Column(length = 100, nullable = false)
    private String fullname;

    @Enumerated(EnumType.STRING)
    private UserStatus status;

    @Enumerated(EnumType.STRING)
    private LoginState isLogin;

    @Column(length = 255, nullable = false)
    private String password;

    @Column(length = 255)
    private String avatar;

    @Column(length = 15, unique = true)
    private String phone;

    @Column(length = 255, nullable = false)
    private String address;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "user_role",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id"))
    private List<Role> roles;

    @Enumerated(EnumType.STRING)
    private VerificationStatus isVerify;

    @Column(columnDefinition = "DATE ")
    private LocalDate createdAt;

    @Column(columnDefinition = "DATE")
    private LocalDate updatedAt;

    @Enumerated(EnumType.STRING)
    private DeletionStatus isDeleted;

    @Column(columnDefinition = "DATE")
    private LocalDate deletedAt;

    @OneToMany(mappedBy = "user")
    private List<CartItem> cartItems;

    @OneToMany(mappedBy = "user")
    private List<Order> orders;
}