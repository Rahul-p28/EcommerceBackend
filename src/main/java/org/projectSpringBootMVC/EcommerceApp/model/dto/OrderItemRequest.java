package org.projectSpringBootMVC.EcommerceApp.model.dto;

public record OrderItemRequest(
        int productId,
        int quantity
) {
}
