package com.danghung.ecommerce.entity;

import com.danghung.ecommerce.enums.OrderStatus;
import com.danghung.ecommerce.enums.PaymentMethod;
import com.danghung.ecommerce.enums.PaymentStatus;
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
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Order extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, foreignKey = @ForeignKey(name = "fk_orders_user"))
    User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "voucher_id", nullable = true, foreignKey = @ForeignKey(name = "fk_orders_voucher"))
    Voucher voucher;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "carrier_id", nullable = true, foreignKey = @ForeignKey(name = "fk_orders_carrier"))
    Carrier carrier;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipper_id", nullable = true, foreignKey = @ForeignKey(name = "fk_orders_shipper"))
    User shipper;

    @Column(name = "recipient_name", length = 150, nullable = false)
    String recipientName;

    @Column(name = "recipient_phone", length = 32, nullable = false)
    String recipientPhone;

    @Column(name = "shipping_address", length = 500, nullable = false)
    String shippingAddress;

    @Column(name = "voucher_code", length = 50)
    String voucherCode;

    @Column(name = "tracking_number", length = 100, unique = true)
    String trackingNumber;

    @Column(name = "estimated_delivery_at")
    LocalDateTime estimatedDeliveryAt;

    @Column(name = "subtotal_amount", precision = 15, scale = 2, nullable = false)
    BigDecimal subtotalAmount;

    @Column(name = "discount_amount", precision = 15, scale = 2, nullable = false)
    BigDecimal discountAmount;

    @Column(name = "shipping_fee", precision = 15, scale = 2, nullable = false)
    BigDecimal shippingFee;

    @Column(name = "grand_total", precision = 15, scale = 2, nullable = false)
    BigDecimal grandTotal;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", length = 20, nullable = false)
    PaymentMethod paymentMethod;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", length = 30, nullable = false)
    PaymentStatus paymentStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "order_status", length = 30, nullable = false)
    OrderStatus orderStatus;

    @Column(name = "note", length = 500)
    String note;

    @Column(name = "cancel_reason", length = 500)
    String cancelReason;
}
