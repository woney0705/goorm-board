package io.goorm.board.enums;

public enum UserRole {
    ADMIN("관리자"),
    BUYER("구매자");

    private final String description;

    UserRole(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public String getAuthority() {
        return "ROLE_" + this.name();
    }
}
