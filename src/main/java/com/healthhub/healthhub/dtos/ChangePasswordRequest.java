package com.healthhub.healthhub.dtos;

import lombok.Data;

/**
 * Request payload for changing a user's password after verifying their current password.
 */
@Data
public class ChangePasswordRequest {
    private String oldPassword;
    private String newPassword;
}
