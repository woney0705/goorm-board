package io.goorm.board.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum SupplierStatus {
    ACTIVE("ACTIVE", "사용중"),
    INACTIVE("INACTIVE", "중지");

    private final String code;
    private final String displayName;

    public static SupplierStatus fromCode(String code) {
        for (SupplierStatus status : values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown SupplierStatus code: " + code);
    }
}