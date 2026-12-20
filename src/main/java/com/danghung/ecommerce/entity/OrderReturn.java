package com.danghung.ecommerce.entity;

import com.danghung.ecommerce.enums.ReturnOriginType;
import com.danghung.ecommerce.enums.ReturnStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Entity
@Table(name = "order_returns")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OrderReturn extends BaseEntity {

    @Version
    @Column(nullable = false)
    Long version;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false, unique = true,
            foreignKey = @ForeignKey(name = "fk_order_returns_order"))
    Order order;

    @Enumerated(EnumType.STRING)
    @Column(name = "origin_type", length = 30, nullable = false)
    ReturnOriginType originType;

    @Column(name = "reason", length = 500, nullable = false)
    String reason;

    @Column(name = "rejection_reason", length = 500)
    String rejectionReason;

    @Column(name = "refund_amount", precision = 15, scale = 2)
    BigDecimal refundAmount;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 30, nullable = false)
    @Builder.Default
    ReturnStatus status = ReturnStatus.PENDING;
}
