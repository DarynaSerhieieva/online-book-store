package online.book.store.dto.order;

import online.book.store.validation.ValidStatusOrder;

public record UpdateOrderStatusRequestDto(
        @ValidStatusOrder
        String status
) {}
