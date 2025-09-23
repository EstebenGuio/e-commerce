package com.blossom.interview.repository;

import com.blossom.interview.model.order.Order;
import com.blossom.interview.model.order.OrderStatus;
import com.blossom.interview.model.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByUser(User user);

    List<Order> findByUserAndStatus(User user, OrderStatus status);

    /**
     * Find the user with most orders in DDBB
     *
     * @return
     */
    @Query("SELECT o.user.username, COUNT(o) as totalOrders " +
            "FROM Order o GROUP BY o.user.username " +
            "ORDER BY totalOrders DESC")
    List<Object[]> findUsersWithMostOrders();
}
