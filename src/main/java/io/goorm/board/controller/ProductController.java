package io.goorm.board.controller;

import io.goorm.board.dto.product.ProductDto;
import io.goorm.board.dto.product.ProductSearchDto;
import io.goorm.board.enums.ProductStatus;
import io.goorm.board.service.CategoryService;
import io.goorm.board.service.ProductService;
import io.goorm.board.service.SupplierService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.LocaleResolver;

@Slf4j
@Controller
@RequiredArgsConstructor
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;
    private final CategoryService categoryService;
    private final SupplierService supplierService;
    private final MessageSource messageSource;
    private final LocaleResolver localeResolver;

    /**
     * 상품 목록 조회
     */
    @GetMapping
    public String list(@ModelAttribute ProductSearchDto searchDto, Model model) {
        log.debug("Product list request with search: {}", searchDto);

        Page<ProductDto> products = productService.findAll(searchDto);

        model.addAttribute("products", products);
        model.addAttribute("search", searchDto);
        model.addAttribute("totalElements", products.getTotalElements());
        model.addAttribute("totalPages", products.getTotalPages());
        model.addAttribute("currentPage", products.getNumber() + 1);

        // 검색 필터용 데이터
        model.addAttribute("categories", categoryService.findAllActive());
        model.addAttribute("productStatuses", ProductStatus.values());

        return "products/list";
    }

    /**
     * 상품 상세 조회
     */
    @GetMapping("/{productSeq}")
    public String detail(@PathVariable Long productSeq, Model model) {
        log.debug("Product detail request for seq: {}", productSeq);

        try {
            ProductDto product = productService.findById(productSeq);
            model.addAttribute("product", product);
            return "products/show";
        } catch (Exception e) {
            log.error("Failed to get product detail for seq: {}", productSeq, e);
            model.addAttribute("errorMessage", e.getMessage());
            return "redirect:/products";
        }
    }

    @GetMapping("/{productSeq}/delete")
    public String delete(@PathVariable Long productSeq, Model model) {
        log.debug("Product delete request for seq: {}", productSeq);

        try {
            productService.delete(productSeq);
            return "redirect:/products";
        } catch (Exception e) {
            log.error("Failed to delete product for seq: {}", productSeq, e);
            model.addAttribute("errorMessage", e.getMessage());
            return "redirect:/products/" + productSeq;
        }
    }
}
