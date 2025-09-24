package io.goorm.board.exception.supplier;

/**
 * 공급업체 코드 중복 시 발생하는 예외
 */
public class SupplierCodeDuplicateException extends RuntimeException {

    private final String code;

    public SupplierCodeDuplicateException(String code) {
        super("이미 존재하는 공급업체 코드입니다. code: " + code);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
