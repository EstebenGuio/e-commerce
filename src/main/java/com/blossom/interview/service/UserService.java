package com.blossom.interview.service;

import com.blossom.interview.dto.UserDTO;
import com.blossom.interview.model.user.User;
import com.blossom.interview.repository.OrderRepository;
import com.blossom.interview.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    /**
     * List all users
     *
     * @return
     */
    public List<UserDTO> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Find user by id
     *
     * @param id
     * @return
     */
    public UserDTO getUserById(Long id) {
        return userRepository.findById(id)
                .map(this::toDTO)
                .orElse(null);
    }

    /**
     * Mapper user to DTO
     *
     * @param user
     * @return
     */
    private UserDTO toDTO(User user) {
        return UserDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole())
                .build();
    }

    /**
     * Find user by username
     *
     * @param username
     * @return
     */
    public UserDTO getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .map(this::toDTO)
                .orElse(null);
    }

    /**
     * Get users with most orders
     *
     * @return
     */
    public List<UserDTO> getTopUsersByOrders() {
        return orderRepository.findUsersWithMostOrders().stream()
                .map(obj -> {
                    String username = (String) obj[0];
                    Long totalOrders = (Long) obj[1];
                    User user = userRepository.findByUsername(username).orElse(null);
                    if (user == null) return null;
                    UserDTO dto = toDTO(user);
                    dto.setTotalOrders(totalOrders.intValue());
                    return dto;
                })
                .filter(dto -> dto != null)
                .collect(Collectors.toList());
    }
}
