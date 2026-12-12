package com.schoolstore.purchaseservice.dto;

import com.schoolstore.purchaseservice.entity.Purchase;
import com.schoolstore.purchaseservice.entity.PurchaseItem;
import com.schoolstore.purchaseservice.entity.PurchaseStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class PurchaseResponse {

    private Long id;
    private Long userId;
    private PurchaseStatus status;
    private double totalAmount;
    private LocalDateTime createdAt;
    private List<PurchaseItemResponse> items;

    public static PurchaseResponse fromPurchase(Purchase purchase) {
        PurchaseResponse response = new PurchaseResponse();
        response.setId(purchase.getId());
        response.setUserId(purchase.getUserId());
        response.setStatus(purchase.getStatus());
        response.setTotalAmount(purchase.getTotalAmount());
        response.setCreatedAt(purchase.getCreatedAt());

        List<PurchaseItemResponse> itemList = new ArrayList<>();
        for (PurchaseItem item : purchase.getItems()) {
            itemList.add(PurchaseItemResponse.fromItem(item));
        }
        response.setItems(itemList);
        return response;
    }
}
