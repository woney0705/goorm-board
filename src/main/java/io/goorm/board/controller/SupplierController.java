package io.goorm.board.controller;

import io.goorm.board.dto.supplier.SupplierCreateDto;
import io.goorm.board.dto.supplier.SupplierDto;
import io.goorm.board.dto.supplier.SupplierSearchDto;
import io.goorm.board.dto.supplier.SupplierUpdateDto;
import io.goorm.board.entity.User;
import io.goorm.board.enums.SupplierStatus;
import io.goorm.board.service.ExcelExportService;
import io.goorm.board.service.SupplierService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 공급업체 관리 컨트롤러
 */
@Slf4j
@Controller
@RequestMapping("/admin/suppliers")
@RequiredArgsConstructor
public class SupplierController {

    private final SupplierService supplierService;
    private final ExcelExportService excelExportService;
    private final MessageSource messageSource;
    private final LocaleResolver localeResolver;

    /**
     * 공급업체 목록 조회
     */
    @GetMapping
    public String list(
            @ModelAttribute SupplierSearchDto searchDto,
            Model model
    ) {
        log.debug("Supplier list request with search: {}", searchDto);

        Page<SupplierDto> suppliers = supplierService.findAll(searchDto);

        model.addAttribute("suppliers", suppliers.getContent());
        model.addAttribute("currentPage", suppliers.getNumber() + 1);
        model.addAttribute("totalPages", suppliers.getTotalPages());
        model.addAttribute("totalElements", suppliers.getTotalElements());
        model.addAttribute("size", suppliers.getSize());
        model.addAttribute("search", searchDto);
        model.addAttribute("statuses", SupplierStatus.values());
        model.addAttribute("pageTitle", "공급업체 관리");

        return "suppliers/list";
    }

    /**
     * 공급업체 등록 폼
     */
    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("supplier", new SupplierCreateDto());
        return "suppliers/form";
    }

    /**
     * 카테고리 등록 처리
     */
    @PostMapping
    public String create(
            @Valid @ModelAttribute("supplier") SupplierCreateDto createDto,
            BindingResult bindingResult,
            @AuthenticationPrincipal User currentUser,
            RedirectAttributes redirectAttributes,
            Model model,
            HttpServletRequest request
    ) {
        log.debug("공급업체 등록 요청: {}", createDto);

        if (bindingResult.hasErrors()) {
            return "suppliers/form";
        }

        // 사용자 정보 설정
        createDto.setCreatedSeq(currentUser.getUserSeq());
        createDto.setUpdatedSeq(currentUser.getUserSeq());

        try {
            SupplierDto savedSupplier = supplierService.create(createDto);
            String message = messageSource.getMessage("supplier.message.create.success", null, localeResolver.resolveLocale(request));
            redirectAttributes.addFlashAttribute("successMessage", message);
            return "redirect:/suppliers/" + savedSupplier.getSupplierSeq();
        } catch (Exception e) {
            log.error("공급업체 등록 실패", e);
            model.addAttribute("errorMessage", e.getMessage());
            return "suppliers/form";
        }
    }

    /**
     * 공급업체 수정 처리
     */
    @PostMapping("/{supplierSeq}")
    public String update(
            @PathVariable Long supplierSeq,
            @Valid @ModelAttribute("supplier") SupplierUpdateDto updateDto,
            BindingResult bindingResult,
            @AuthenticationPrincipal User currentUser,
            RedirectAttributes redirectAttributes,
            Model model,
            HttpServletRequest request
    ) {
        log.debug("공급업체 수정 요청 seq: {}", supplierSeq);

        updateDto.setSupplierSeq(supplierSeq);

        if (bindingResult.hasErrors()) {
            return "suppliers/form";
        }

        // 사용자 정보 설정
        updateDto.setUpdatedSeq(currentUser.getUserSeq());

        try {
            SupplierDto updatedSupplier = supplierService.update(updateDto);
            String message = messageSource.getMessage("supplier.message.update.success", null, localeResolver.resolveLocale(request));
            redirectAttributes.addFlashAttribute("successMessage", message);
            return "redirect:/suppliers/" + updatedSupplier.getSupplierSeq();
        } catch (Exception e) {
            log.error("공급업체 수정 실패", e);
            model.addAttribute("errorMessage", e.getMessage());
            return "suppliers/form";
        }
    }

    /**
     * 공급업체 상세 조회
     */
    @GetMapping("/{supplierSeq}")
    public String detail(
            @PathVariable Long supplierSeq,
            Model model
    ) {
        log.debug("Supplier detail request for seq: {}", supplierSeq);

        try {
            SupplierDto supplier = supplierService.findById(supplierSeq);
            model.addAttribute("supplier", supplier);
            return "suppliers/show";
        } catch (Exception e) {
            log.error("Failed to get supplier detail for seq: {}", supplierSeq, e);
            model.addAttribute("errorMessage", e.getMessage());
            return "redirect:/suppliers";
        }
    }

    /**
     * 공급업체 수정 폼
     */
    @GetMapping("/{supplierSeq}/edit")
    public String editForm(
            @PathVariable Long supplierSeq,
            Model model
    ) {
        log.debug("Supplier edit form request for seq: {}", supplierSeq);

        try {
            SupplierDto supplier = supplierService.findById(supplierSeq);

            SupplierUpdateDto updateDto = SupplierUpdateDto.builder()
                    .supplierSeq(supplier.getSupplierSeq())
                    .contactPerson(supplier.getContactPerson())
                    .name(supplier.getName())
                    .phone(supplier.getPhone())
                    .email(supplier.getEmail())
                    .address(supplier.getAddress())
                    .description(supplier.getDescription())
                    .build();

            model.addAttribute("supplier", updateDto);
            return "suppliers/form";
        } catch (Exception e) {
            log.error("Failed to get supplier for edit form, seq: {}", supplierSeq, e);
            model.addAttribute("errorMessage", e.getMessage());
            return "redirect:/suppliers";
        }
    }

    /**
     * 공급업체 활성화
     */
    @PostMapping("/{supplierSeq}/activate")
    public String activate(
            @PathVariable Long supplierSeq,
            RedirectAttributes redirectAttributes,
            HttpServletRequest request
    ) {
        log.debug("Activating supplier seq: {}", supplierSeq);

        try {
            supplierService.activate(supplierSeq);
            String message = messageSource.getMessage("supplier.message.activate.success", null, localeResolver.resolveLocale(request));
            redirectAttributes.addFlashAttribute("successMessage", message);
        } catch (Exception e) {
            log.error("Failed to activate supplier", e);
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/suppliers";
    }

    /**
     * 카테고리 비활성화
     */
    @PostMapping("/{supplierSeq}/deactivate")
    public String deactivate(
            @PathVariable Long supplierSeq,
            RedirectAttributes redirectAttributes,
            HttpServletRequest request
    ) {
        log.debug("Deactivating supplier seq: {}", supplierSeq);

        try {
            supplierService.deactivate(supplierSeq);
            String message = messageSource.getMessage("supplier.message.deactivate.success", null, localeResolver.resolveLocale(request));
            redirectAttributes.addFlashAttribute("successMessage", message);
        } catch (Exception e) {
            log.error("Failed to deactivate supplier", e);
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/suppliers";
    }


    /**
     * 활성 카테고리 목록 API
     */
    @GetMapping("/active")
    @ResponseBody
    public ResponseEntity<Object> getActiveSuppliers() {
        try {
            return ResponseEntity.ok(supplierService.findAllActive());
        } catch (Exception e) {
            log.error("Failed to get active suppliers", e);
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * 공급업체 목록 Excel 다운로드
     */
    @GetMapping("/excel")
    public ResponseEntity<byte[]> downloadExcel(@ModelAttribute SupplierSearchDto searchDto, HttpServletRequest request) {
        try {
            log.debug("Excel download request with search: {}", searchDto);

            // 서비스에서 Excel 데이터 생성
            byte[] excelData = supplierService.exportToExcel(searchDto);

            // 파일명 생성 (한글 지원)
            String fileName = excelExportService.generateFileName("공급업체목록", localeResolver.resolveLocale(request));

            // HTTP 헤더 설정
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", fileName);

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(excelData);

        } catch (Exception e) {
            log.error("Failed to download Excel", e);
            return ResponseEntity.internalServerError().build();
        }
    }
}