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
@Table(name = "addresses")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Address extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, foreignKey = @ForeignKey(name = "fk_addresses_user"))
    User user;

    @Column(name = "recipient_name", length = 150, nullable = false)
    String recipientName;

    @Column(name = "recipient_phone", length = 32, nullable = false)
    String recipientPhone;

    @Column(name = "province", length = 120, nullable = false)
    String province;

    @Column(name = "ward", length = 120, nullable = false)
    String ward;

    @Column(name = "address_line", length = 255, nullable = false)
    String addressLine;

    @Column(name = "is_default", nullable = false)
    @Builder.Default
    Boolean isDefault = false;

    public String getFullAddress() {
        return String.join(", ", addressLine, ward, province);
    }
}
