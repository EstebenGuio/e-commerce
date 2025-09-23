package com.blossom.interview.service;

import com.blossom.interview.dto.UserDTO;
import com.blossom.interview.model.user.Role;
import com.blossom.interview.model.user.User;
import com.blossom.interview.repository.OrderRepository;
import com.blossom.interview.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private UserService userService;

    private User user1;
    private User user2;

    @BeforeEach
    void setUp() {
        user1 = User.builder()
                .id(1L)
                .username("john")
                .email("john@example.com")
                .role(Role.CUSTOMER)
                .build();

        user2 = User.builder()
                .id(2L)
                .username("alice")
                .email("alice@example.com")
                .role(Role.CUSTOMER)
                .build();
    }

    @Test
    void getUserByUsername_shouldReturnUserDTO() {
        // given
        when(userRepository.findByUsername("john")).thenReturn(Optional.of(user1));

        // when
        UserDTO result = userService.getUserByUsername("john");

        // then
        assertThat(result).isNotNull();
        assertThat(result.getUsername()).isEqualTo("john");
        assertThat(result.getEmail()).isEqualTo("john@example.com");
    }

    @Test
    void getTopUsersByOrders_shouldReturnListOfUserDTOs() {
        // given
        Object[] row1 = new Object[]{user1, 5L};
        Object[] row2 = new Object[]{user2, 3L};
        when(orderRepository.findUsersWithMostOrders()).thenReturn(Arrays.asList(row1, row2));

        // when
        List<UserDTO> result = userService.getTopUsersByOrders();

        // then
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getUsername()).isEqualTo("john");
        assertThat(result.get(0).getTotalOrders()).isEqualTo(5);
        assertThat(result.get(1).getUsername()).isEqualTo("alice");
        assertThat(result.get(1).getTotalOrders()).isEqualTo(3);
    }
}
