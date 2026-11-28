package com.campus.hub;

import com.campus.hub.entity.enums.UserRole;
import com.campus.hub.exception.BadRequestException;
import com.campus.hub.security.AccessPolicy;
import com.campus.hub.security.RegistrationPolicy;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

class SecurityPolicyTests {
    @Test
    void selfRegistrationAllowsOnlyStudentAndAlumni() {
        assertDoesNotThrow(() -> RegistrationPolicy.validateSelfRegistrationRole(UserRole.STUDENT));
        assertDoesNotThrow(() -> RegistrationPolicy.validateSelfRegistrationRole(UserRole.ALUMNI));
        assertThrows(BadRequestException.class, () -> RegistrationPolicy.validateSelfRegistrationRole(UserRole.ADMIN));
    }

    @Test
    void userScopedAccessRequiresSelfOrAdministrator() {
        assertTrue(AccessPolicy.canAccessUser(7L, 7L, "STUDENT"));
        assertTrue(AccessPolicy.canAccessUser(2L, 7L, "ADMIN"));
        assertFalse(AccessPolicy.canAccessUser(2L, 7L, "STUDENT"));
        assertFalse(AccessPolicy.canAccessUser(null, 7L, "ADMIN"));
    }
}
