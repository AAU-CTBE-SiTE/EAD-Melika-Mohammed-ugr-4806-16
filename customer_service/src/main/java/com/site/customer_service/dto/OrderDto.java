package com.site.customer_service.dto;

// Same fields as the Orders document in Lab 11's OrderService.
// customer_service has no Orders entity, so this class just holds
// the JSON that OrderService sends back.
public record OrderDto(
        String id,          // MongoDB id of the order
        String customerId,  // id of the customer
        String product,
        Double amount
) {
}
