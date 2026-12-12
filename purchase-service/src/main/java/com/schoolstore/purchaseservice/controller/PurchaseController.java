package com.schoolstore.purchaseservice.controller;

import com.schoolstore.purchaseservice.dto.PurchaseRequest;
import com.schoolstore.purchaseservice.dto.PurchaseResponse;
import com.schoolstore.purchaseservice.dto.StatusUpdateRequest;
import com.schoolstore.purchaseservice.service.PurchaseService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/purchases")
public class PurchaseController {

    private final PurchaseService purchaseService;

    public PurchaseController(PurchaseService purchaseService) {
        this.purchaseService = purchaseService;
    }

    @Operation(summary = "Buy products (customer)")
    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    @ResponseStatus(HttpStatus.CREATED)
    public PurchaseResponse create(@Valid @RequestBody PurchaseRequest request, Authentication auth) {
        return purchaseService.createPurchase(request, (Long) auth.getPrincipal());
    }

    @Operation(summary = "Get my purchases (customer)")
    @GetMapping("/my")
    @PreAuthorize("hasRole('CUSTOMER')")
    public List<PurchaseResponse> getMine(Authentication auth) {
        return purchaseService.getMyPurchases((Long) auth.getPrincipal());
    }

    @Operation(summary = "Get all purchases (admin)")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<PurchaseResponse> getAll() {
        return purchaseService.getAllPurchases();
    }

    @Operation(summary = "Get one purchase (owner or admin)")
    @GetMapping("/{id}")
    public PurchaseResponse getOne(@PathVariable Long id, Authentication auth) {
        return purchaseService.getPurchase(id, (Long) auth.getPrincipal(), isAdmin(auth));
    }

    @Operation(summary = "Cancel a purchase before it is shipped (owner or admin)")
    @PatchMapping("/{id}/cancel")
    public PurchaseResponse cancel(@PathVariable Long id, Authentication auth) {
        return purchaseService.cancelPurchase(id, (Long) auth.getPrincipal(), isAdmin(auth));
    }

    @Operation(summary = "Change the status of a purchase (admin)")
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public PurchaseResponse updateStatus(@PathVariable Long id, @Valid @RequestBody StatusUpdateRequest request) {
        return purchaseService.updateStatus(id, request.getStatus());
    }

    private boolean isAdmin(Authentication auth) {
        return auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }
}
