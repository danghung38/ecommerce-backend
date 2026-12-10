package com.danghung.ecommerce.entity;

import com.danghung.ecommerce.enums.DiscountType;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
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
@Table(name = "vouchers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Voucher extends BaseEntity {

    @Column(name = "code", length = 50, nullable = false, unique = true)
    String code;

    @Enumerated(EnumType.STRING)
    @Column(name = "discount_type", length = 20, nullable = false)
    DiscountType discountType;

    @Column(name = "discount_value", precision = 15, scale = 2, nullable = false)
    BigDecimal discountValue;

    @Column(name = "min_order_amount", precision = 15, scale = 2, nullable = false)
    @Builder.Default
    BigDecimal minOrderAmount = BigDecimal.ZERO;

    @Column(name = "max_discount_amount", precision = 15, scale = 2)
    BigDecimal maxDiscountAmount;

    @Column(name = "usage_limit")
    Integer usageLimit;

    @Column(name = "used_count", nullable = false)
    @Builder.Default
    Integer usedCount = 0;

    @Column(name = "start_at", nullable = false)
    LocalDateTime startAt;

    @Column(name = "end_at", nullable = false)
    LocalDateTime endAt;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    Boolean isActive = false;

    public void incrementUsedCount() {
        usedCount = usedCount == null ? 1 : usedCount + 1;
    }
}
