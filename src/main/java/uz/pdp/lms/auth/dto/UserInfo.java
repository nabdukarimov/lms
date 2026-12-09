package uz.pdp.lms.auth.dto;

import uz.pdp.lms.user.Role;
import uz.pdp.lms.user.User;

public record UserInfo(Long id, String login, String fullName, Role role) {

    public static UserInfo from(User user) {
        return new UserInfo(user.getId(), user.getLogin(), user.getFullName(), user.getRole());
    }
}
