package io.goorm.board.service;

import io.goorm.board.dto.supplier.SupplierCreateDto;
import io.goorm.board.dto.supplier.SupplierDto;
import io.goorm.board.dto.supplier.SupplierSearchDto;
import io.goorm.board.dto.supplier.SupplierUpdateDto;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * 공급업체 서비스 인터페이스
 */
public interface SupplierService {

    /**
     * 공급업체 등록
     */
    SupplierDto create(SupplierCreateDto createDto);

    /**
     * 공급업체 수정
     */
    SupplierDto update(SupplierUpdateDto updateDto);

    /**
     * 공급업체 단건 조회
     */
    SupplierDto findById(Long supplierSeq);

    /**
     * 공급업체 목록 조회 (페이징)
     */
    Page<SupplierDto> findAll(SupplierSearchDto searchDto);

    /**
     * Excel 내보내기용 공급업체 목록 조회 (페이징 없음)
     */
    List<SupplierDto> findAllForExport(SupplierSearchDto searchDto);

    /**
     * 공급업체 목록 Excel 내보내기
     */
    byte[] exportToExcel(SupplierSearchDto searchDto);

    /**
     * 활성 공급업체 목록 조회
     */
    List<SupplierDto> findAllActive();

    /**
     * 수정용 공급업체 목록 조회 (활성 + 현재 선택된 공급업체)
     */
    List<SupplierDto> findAllActiveOrSelected(Long selectedSupplierSeq);

    /**
     * 공급업체 상세 조회
     */
    SupplierDto findBySeq(Long supplierSeq);


    /**
     * 공급자 활성화
     */
    void activate(Long supplierSeq);

    /**
     * 공급자 비활성화
     */
    void deactivate(Long supplierSeq);

}