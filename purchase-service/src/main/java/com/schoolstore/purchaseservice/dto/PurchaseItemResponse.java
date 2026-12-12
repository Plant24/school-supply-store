package com.schoolstore.purchaseservice.dto;

import com.schoolstore.purchaseservice.entity.PurchaseItem;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PurchaseItemResponse {

    private Long productId;
    private String productName;
    private double unitPrice;
    private int quantity;
    private double subtotal;

    public static PurchaseItemResponse fromItem(PurchaseItem item) {
        PurchaseItemResponse response = new PurchaseItemResponse();
        response.setProductId(item.getProductId());
        response.setProductName(item.getProductName());
        response.setUnitPrice(item.getUnitPrice());
        response.setQuantity(item.getQuantity());
        response.setSubtotal(item.getSubtotal());
        return response;
    }
}
