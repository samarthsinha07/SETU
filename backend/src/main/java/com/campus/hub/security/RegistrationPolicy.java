package com.campus.hub.security;

import com.campus.hub.entity.enums.UserRole;
import com.campus.hub.exception.BadRequestException;

public final class RegistrationPolicy {
    private RegistrationPolicy() {}

    public static void validateSelfRegistrationRole(UserRole role) {
        if (role != UserRole.STUDENT && role != UserRole.ALUMNI) {
            throw new BadRequestException("Self-registration is limited to student and alumni accounts");
        }
    }
}
