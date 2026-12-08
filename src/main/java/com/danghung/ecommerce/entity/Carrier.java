package com.danghung.ecommerce.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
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
@Table(name = "carriers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Carrier extends BaseEntity {

    @Column(name = "name", length = 150, nullable = false, unique = true)
    String name;

    @Column(name = "base_fee", precision = 15, scale = 2, nullable = false)
    BigDecimal baseFee;

    @Column(name = "estimated_days", nullable = false)
    @Builder.Default
    Integer estimatedDays = 3;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    boolean isActive = true;
}
