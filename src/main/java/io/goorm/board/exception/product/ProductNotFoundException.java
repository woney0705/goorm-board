package io.goorm.board.exception.product;

public class ProductNotFoundException extends RuntimeException {
    private final Long productSeq;

    public ProductNotFoundException(Long productSeq) {
        super("Post not found with id: " + productSeq);
        this.productSeq = productSeq;
    }

    public ProductNotFoundException(String message) {
        super(message);
        this.productSeq = null;
    }

    public Long getProductSeq() {
        return productSeq;
    }
}
