package com.campus.hub.security;

public final class AccessPolicy {
    private AccessPolicy() {}

    public static boolean canAccessUser(Long actorId, Long targetId, String actorRole) {
        return actorId != null && targetId != null
                && (actorId.equals(targetId) || "ADMIN".equals(actorRole));
    }
}
