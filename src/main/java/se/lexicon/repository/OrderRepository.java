package se.lexicon.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import se.lexicon.entity.Order;
import se.lexicon.entity.OrderStatus;

import java.time.Instant;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByCustomerId(Long customerId);

    @EntityGraph(attributePaths = "items")
    List<Order> findByOrderStatusWithItems(OrderStatus orderStatus);

    List<Order> findByOrderDateAfter(Instant dateTime);

    List<Order> findByOrderDateBetween(Instant startDateTime, Instant endDateTime);

    List<Order> findByItemsProductId(Long productId);
    
    long countByOrderStatus(OrderStatus orderStatus);
    
    List<Order> findByCustomerIdAndOrderStatus(Long customerId, OrderStatus orderStatus);
}
