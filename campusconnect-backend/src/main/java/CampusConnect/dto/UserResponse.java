package CampusConnect.dto;

import CampusConnect.entity.User;

public record UserResponse(int userId, String name, String email, User.Role role) {
    public static UserResponse from(User user) {
        return new UserResponse(user.getUserId(), user.getName(), user.getEmail(), user.getRole());
    }
}
