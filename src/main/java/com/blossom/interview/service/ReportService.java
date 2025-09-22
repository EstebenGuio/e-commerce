package com.blossom.interview.service;

import com.blossom.interview.dto.UserOrdersDTO;
import com.blossom.interview.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final OrderRepository orderRepository;

    /**
     * Find users with most orders
     *
     * @return
     */
    public List<UserOrdersDTO> getUsersWithMostOrders() {
        List<Object[]> results = orderRepository.findUsersWithMostOrders();
        return results.stream()
                .map(r -> new UserOrdersDTO((String) r[0], ((Long) r[1]).intValue()))
                .collect(Collectors.toList());
    }

}
