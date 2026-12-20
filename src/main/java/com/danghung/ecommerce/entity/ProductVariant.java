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

@Entity
@Table(name = "product_variants")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProductVariant extends BaseEntity {

    @Version
    @Column(nullable = false)
    Long version;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false, foreignKey = @ForeignKey(name = "fk_variants_product"))
    Product product;

    @Column(name = "sku", length = 100, nullable = false, unique = true)
    String sku;

    @Column(name = "variant_name", length = 150, nullable = false)
    String variantName;

    @Column(name = "weight_gram", nullable = false)
    @Builder.Default
    Integer weightGram = 0;

    @Column(name = "price", precision = 15, scale = 2, nullable = false)
    BigDecimal price;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    Boolean isActive = true;

    public void softDelete() {
        if (!Boolean.TRUE.equals(getDeleted())) {
            sku = sku.substring(0, Math.min(sku.length(), 50)) + "_del_" + getId();
        }
        setDeleted(true);
        isActive = false;
    }

    public boolean isActiveForSale() {
        return !Boolean.TRUE.equals(getDeleted())
                && Boolean.TRUE.equals(isActive)
                && product != null
                && !Boolean.TRUE.equals(product.getDeleted())
                && Boolean.TRUE.equals(product.getIsActive());
    }

    public boolean isAvailableFor(int requestedQuantity, int quantityInStock) {
        return isActiveForSale() && requestedQuantity <= quantityInStock;
    }
}
