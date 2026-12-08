package com.danghung.ecommerce.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class User extends BaseEntity {

    @Column(name = "email", length = 254, nullable = false, unique = true)
    String email;

    @Column(name = "phone", length = 32, nullable = false, unique = true)
    String phone;

    @Column(name = "password", length = 255, nullable = false)
    String password;

    @Column(name = "full_name", length = 150, nullable = false)
    String fullName;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    boolean isActive = false;

    @Column(name = "is_blocked", nullable = false)
    @Builder.Default
    boolean isBlocked = false;
}
