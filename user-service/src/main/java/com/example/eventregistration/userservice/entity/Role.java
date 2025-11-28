package com.example.eventregistration.userservice.entity;

/**
 * Enum representing user roles in the system
 */
public enum Role {
    ROLE_USER("User"),
    ROLE_ADMIN("Administrator"),
    ROLE_MODERATOR("Moderator");
    
    private final String displayName;
    
    Role(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    /**
     * Get role without the ROLE_ prefix for display purposes
     */
    public String getSimpleName() {
        return this.name().replace("ROLE_", "");
    }
    
    /**
     * Check if this role has admin privileges
     */
    public boolean isAdmin() {
        return this == ROLE_ADMIN;
    }
    
    /**
     * Check if this role has moderator or higher privileges
     */
    public boolean isModerator() {
        return this == ROLE_ADMIN || this == ROLE_MODERATOR;
    }
}
