package online.book.store.repository.order;

import java.util.Optional;
import online.book.store.model.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {
    @EntityGraph(attributePaths = {"orderItems", "orderItems.book"})
    Page<Order> findAllByUserEmail(Pageable pageable, String email);

    Optional<Order> findByUserEmailAndId(String email, Long id);
}
