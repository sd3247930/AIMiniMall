package com.minimall.dto;

import com.minimall.entity.User;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户信息响应（不包含密码）
 */
@Data
public class UserDto {

    private Long id;
    private String username;
    private String nickname;
    private String phone;
    private String address;
    private String role;
    private LocalDateTime createdAt;

    public static UserDto from(User user) {
        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setNickname(user.getNickname());
        dto.setPhone(user.getPhone());
        dto.setAddress(user.getAddress());
        dto.setRole(user.getRole());
        dto.setCreatedAt(user.getCreatedAt());
        return dto;
    }
}
