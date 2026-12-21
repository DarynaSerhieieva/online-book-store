package online.book.store.dto.order;

public record OrderItemDto(
        Long id,
        Long bookId,
        int quantity
) {}
