package com.ecommerce.cart.entity;

import lombok.*;

import java.io.Serializable;
import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class CartItem implements Serializable {
    private String productId;
    private String productName;
    private int quantity;
    private BigDecimal unitPrice;
}
