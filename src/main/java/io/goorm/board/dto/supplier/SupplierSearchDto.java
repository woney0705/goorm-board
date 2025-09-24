package io.goorm.board.dto.supplier;

import io.goorm.board.dto.common.BaseSearchConditionDto;
import io.goorm.board.enums.SupplierStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * 카테고리 검색용 DTO
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class SupplierSearchDto extends BaseSearchConditionDto {

    private String email;
    private SupplierStatus status;

    /**
     * 상태 필터 여부 확인
     */
    public boolean hasStatus() {
        return status != null;
    }

    public boolean hasEmail() { return email != null; }

    @Override
    public boolean isEmpty() {
        return !hasKeyword() && !hasStatus();
    }

    /**
     * 검색 조건 존재 여부 확인
     */
    public boolean hasSearchCondition() {
        return hasKeyword() || hasStatus();
    }

}