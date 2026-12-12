package com.schoolstore.purchaseservice.service;

import com.schoolstore.purchaseservice.client.ProductClient;
import com.schoolstore.purchaseservice.dto.*;
import com.schoolstore.purchaseservice.entity.Purchase;
import com.schoolstore.purchaseservice.entity.PurchaseItem;
import com.schoolstore.purchaseservice.entity.PurchaseStatus;
import com.schoolstore.purchaseservice.exception.ConflictException;
import com.schoolstore.purchaseservice.exception.NotFoundException;
import com.schoolstore.purchaseservice.repository.PurchaseRepository;
import feign.FeignException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class PurchaseService {

    private final PurchaseRepository purchaseRepository;
    private final ProductClient productClient;

    public PurchaseService(PurchaseRepository purchaseRepository, ProductClient productClient) {
        this.purchaseRepository = purchaseRepository;
        this.productClient = productClient;
    }

    public PurchaseResponse createPurchase(PurchaseRequest request, Long userId) {
        Purchase purchase = new Purchase();
        purchase.setUserId(userId);
        double total = 0;

        // check all items first
        for (ItemRequest itemRequest : request.getItems()) {
            ProductDto product = getProduct(itemRequest.getProductId());

            if (product.getStock() < itemRequest.getQuantity()) {
                throw new ConflictException("Not enough stock for " + product.getName());
            }

            PurchaseItem item = new PurchaseItem();
            item.setProductId(product.getId());
            item.setProductName(product.getName());
            item.setUnitPrice(product.getPrice());
            item.setQuantity(itemRequest.getQuantity());
            item.setSubtotal(product.getPrice() * itemRequest.getQuantity());
            purchase.addItem(item);
            total += item.getSubtotal();
        }

        // then take them from the stock
        for (PurchaseItem item : purchase.getItems()) {
            productClient.updateStock(item.getProductId(), new StockUpdateRequest(-item.getQuantity()));
        }

        purchase.setTotalAmount(total);
        return PurchaseResponse.fromPurchase(purchaseRepository.save(purchase));
    }

    public List<PurchaseResponse> getMyPurchases(Long userId) {
        return toResponses(purchaseRepository.findByUserId(userId));
    }

    public List<PurchaseResponse> getAllPurchases() {
        return toResponses(purchaseRepository.findAll());
    }

    public PurchaseResponse getPurchase(Long id, Long userId, boolean isAdmin) {
        Purchase purchase = findPurchase(id);
        checkOwner(purchase, userId, isAdmin);
        return PurchaseResponse.fromPurchase(purchase);
    }

    public PurchaseResponse cancelPurchase(Long id, Long userId, boolean isAdmin) {
        Purchase purchase = findPurchase(id);
        checkOwner(purchase, userId, isAdmin);

        if (purchase.getStatus() != PurchaseStatus.PENDING && purchase.getStatus() != PurchaseStatus.PAID) {
            throw new ConflictException("Purchase cannot be cancelled when it is " + purchase.getStatus());
        }

        // return the items to the stock
        for (PurchaseItem item : purchase.getItems()) {
            productClient.updateStock(item.getProductId(), new StockUpdateRequest(item.getQuantity()));
        }

        purchase.setStatus(PurchaseStatus.CANCELLED);
        return PurchaseResponse.fromPurchase(purchaseRepository.save(purchase));
    }

    // PENDING -> PAID -> SHIPPED -> DELIVERED, one step at a time
    public PurchaseResponse updateStatus(Long id, PurchaseStatus newStatus) {
        Purchase purchase = findPurchase(id);
        PurchaseStatus current = purchase.getStatus();

        boolean ok = (current == PurchaseStatus.PENDING && newStatus == PurchaseStatus.PAID)
                || (current == PurchaseStatus.PAID && newStatus == PurchaseStatus.SHIPPED)
                || (current == PurchaseStatus.SHIPPED && newStatus == PurchaseStatus.DELIVERED);
        if (!ok) {
            throw new ConflictException("Cannot change status from " + current + " to " + newStatus);
        }

        purchase.setStatus(newStatus);
        return PurchaseResponse.fromPurchase(purchaseRepository.save(purchase));
    }

    private void checkOwner(Purchase purchase, Long userId, boolean isAdmin) {
        if (!isAdmin && !purchase.getUserId().equals(userId)) {
            throw new AccessDeniedException("Not your purchase");
        }
    }

    private ProductDto getProduct(Long productId) {
        try {
            return productClient.getProduct(productId);
        } catch (FeignException.NotFound e) {
            throw new NotFoundException("Product " + productId + " not found");
        }
    }

    private Purchase findPurchase(Long id) {
        return purchaseRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Purchase not found"));
    }

    private List<PurchaseResponse> toResponses(List<Purchase> purchases) {
        List<PurchaseResponse> list = new ArrayList<>();
        for (Purchase purchase : purchases) {
            list.add(PurchaseResponse.fromPurchase(purchase));
        }
        return list;
    }
}
