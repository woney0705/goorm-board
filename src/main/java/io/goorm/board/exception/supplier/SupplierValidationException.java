package io.goorm.board.exception.supplier;

/**
 * 카테고리 유효성 검사 실패 시 발생하는 예외
 */
public class SupplierValidationException extends RuntimeException {

    public SupplierValidationException(String message) {
        super(message);
    }

    public SupplierValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}