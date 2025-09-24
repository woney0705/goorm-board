package io.goorm.board.service.impl;

import io.goorm.board.dto.supplier.*;
import io.goorm.board.exception.supplier.SupplierNotFoundException;
import io.goorm.board.mapper.SupplierMapper;
import io.goorm.board.service.ExcelExportService;
import io.goorm.board.service.SupplierService;
import io.goorm.board.util.ExcelUtil.CellType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 공급업체 서비스 구현
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SupplierServiceImpl implements SupplierService {

    private final SupplierMapper supplierMapper;
    private final ExcelExportService excelExportService;

    @Override
    @Transactional
    public SupplierDto create(SupplierCreateDto createDto) {
        log.debug("Creating supplier: {}", createDto.getName());

        SupplierDto supplierDto = SupplierDto.builder()
                .name(createDto.getName())
                .contactPerson(createDto.getContactPerson())
                .phone(createDto.getPhone())
                .email(createDto.getEmail())
                .address(createDto.getAddress())
                .description(createDto.getDescription())
                .isActive(true) // 신규 등록 시 활성화
                .createdSeq(createDto.getCreatedSeq())
                .updatedSeq(createDto.getUpdatedSeq())
                .build();

        int result = supplierMapper.insert(supplierDto);
        if(result <= 0) {
            throw new RuntimeException("카테고리 등록에 실패했습니다.");
        }

        log.info("Supplier created successfully with seq: {}", supplierDto.getSupplierSeq());

        return supplierDto;
    }

    @Override
    @Transactional
    public SupplierDto update(SupplierUpdateDto updateDto) {
        log.debug("Updating supplier with seq: {}", updateDto.getSupplierSeq());

        SupplierDto existingSupplier = supplierMapper.findBySeq(updateDto.getSupplierSeq());
        if(existingSupplier == null) {
            throw new SupplierNotFoundException(updateDto.getSupplierSeq());
        }

        SupplierDto supplierDto = SupplierDto.builder()
                .supplierSeq(updateDto.getSupplierSeq())
                .name(updateDto.getName())
                .contactPerson(updateDto.getContactPerson())
                .phone(updateDto.getPhone())
                .email(updateDto.getEmail())
                .address(updateDto.getAddress())
                .description(updateDto.getDescription())
                .updatedSeq(updateDto.getUpdatedSeq())
                .build();

        int result = supplierMapper.update(supplierDto);
        if(result <= 0) {
            throw  new RuntimeException("공급업체 수정에 실패했습니다.");
        }

        return supplierMapper.findBySeq(updateDto.getSupplierSeq());
    }

    @Override
    public SupplierDto findById(Long supplierSeq) {
        SupplierDto supplier = supplierMapper.findBySeq(supplierSeq);
        if(supplier == null) {
            throw new SupplierNotFoundException(supplierSeq);
        }
        return supplier;
    }

    @Override
    public Page<SupplierDto> findAll(SupplierSearchDto searchDto) {
        List<SupplierDto> suppliers = supplierMapper.findAll(searchDto);
        int total = supplierMapper.count(searchDto);

        PageRequest pageRequest = PageRequest.of(
                Math.max(0, searchDto.getPage() - 1),
                searchDto.getSize()
        );

        return new PageImpl<>(suppliers, pageRequest, total);
    }

    @Override
    public List<SupplierDto> findAllForExport(SupplierSearchDto searchDto) {

        searchDto.setPage(0);
        searchDto.setSize(Integer.MAX_VALUE);

        return supplierMapper.findAllForExcel(searchDto);
    }

    @Override
    public byte[] exportToExcel(SupplierSearchDto searchDto) {
        List<SupplierDto> suppliers = findAllForExport(searchDto);

        List<SupplierExcelDto> excelSuppliers = suppliers.stream()
                .map(this::convertToExcelDto)
                .toList();

        String[] headers = {"업체명",
                "담당자명",
                "이메일",
                "전화번호",
                "주소",
                "설명",
                "상태",
                "등록일",
                "수정일"};

        CellType[] columnTypes = {
                CellType.STRING,  // 카테고리명
                CellType.STRING,  // 설명
                CellType.STRING,  // 상태
                CellType.STRING,   // 등록일
                CellType.STRING,  // 카테고리명
                CellType.STRING,  // 설명
                CellType.STRING,  // 상태
                CellType.STRING,   // 등록일
                CellType.STRING   // 등록일
        };


        return excelExportService.exportToExcelWithTypes("공급업체목록", headers, excelSuppliers,
                this::mapToRowDataWithTypes, columnTypes, LocaleContextHolder.getLocale());
    }

    @Override
    public List<SupplierDto> findAllActive() {
        log.debug("활성 공급업체 목록 조회");
        return supplierMapper.findAllActive();
    }

    @Override
    public List<SupplierDto> findAllActiveOrSelected(Long selectedSupplierSeq) {
        log.debug("수정용 공급업체 목록 조회 (활성 + 선택된 공급업체: {})", selectedSupplierSeq);
        if (selectedSupplierSeq == null) {
            return findAllActive();
        }
        return supplierMapper.findAllActiveOrSelected(selectedSupplierSeq);
    }

    @Override
    public SupplierDto findBySeq(Long supplierSeq) {
        return findById(supplierSeq);
    }

    @Override
    @Transactional
    public void deactivate(Long supplierSeq) {
        log.debug("Deactivating supplier with seq: {}", supplierSeq);

        SupplierDto supplier = supplierMapper.findBySeq(supplierSeq);
        if(supplier == null) {
            throw new SupplierNotFoundException(supplierSeq);
        }

        int result = supplierMapper.deactivate(supplierSeq);
        if(result <= 0) {
            throw new RuntimeException("공급업체 비활성화에 실패했습니다.");
        }

        log.info("Supplier deactivated successfully with seq: {}", supplierSeq);
    }

    @Override
    @Transactional
    public void activate(Long supplierSeq) {
        log.debug("Activating supplier with seq: {}", supplierSeq);

        SupplierDto supplier = supplierMapper.findBySeq(supplierSeq);
        if(supplier == null) {
            throw new SupplierNotFoundException(supplierSeq);
        }

        int result = supplierMapper.activate(supplierSeq);
        if(result <= 0) {
            throw new RuntimeException("공급업체 활성화에 실패했습니다.");
        }

        log.info("Supplier activated successfully with seq: {}", supplierSeq);
    }

    /**
     * SupplierDto를 SupplierExcelDto로 변환
     */
    private SupplierExcelDto convertToExcelDto(SupplierDto supplier) {
        return SupplierExcelDto.builder()
                .name(supplier.getName())
                .contactPerson(supplier.getContactPerson())
                .email(supplier.getEmail())
                .phone(supplier.getPhone())
                .address(supplier.getAddress())
                .description(supplier.getDescription())
                .status(supplier.getStatus() != null ? supplier.getStatus().getDisplayName() : "")
                .createdAt(supplier.getCreatedAt())
                .updatedAt(supplier.getUpdatedAt())
                .build();
    }

    /**
     * SupplierExcelDto Excel 행 데이터로 변환 (타입별 Object 배열)
     */
    private Object[] mapToRowDataWithTypes(SupplierExcelDto supplier) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        return new Object[] {
                supplier.getName(),                         // STRING
                supplier.getContactPerson(),
                supplier.getEmail(),
                supplier.getPhone(),
                supplier.getAddress(),
                supplier.getDescription(),
                supplier.getStatus(),
                supplier.getCreatedAt() != null ? supplier.getCreatedAt().format(formatter) : "",
                supplier.getUpdatedAt() != null ? supplier.getUpdatedAt().format(formatter) : ""// STRING
        };
    }
}