package io.goorm.board.controller;

import io.goorm.board.entity.User;
import io.goorm.board.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequiredArgsConstructor
@RequestMapping("/buyer")
public class BuyerController {

    private final UserService userService;

    @GetMapping("/dashboard")
    public String dashboard(Model model, @AuthenticationPrincipal User user) {
        User fullUser = userService.findUserWithCompany(user.getUserSeq());
        model.addAttribute("user", fullUser);
        model.addAttribute("pageTitle", "구매자 대시보드");

        return "buyer/dashboard";
    }

    @GetMapping("/orders")
    public String orders(Model model) {
        model.addAttribute("pageTitle", "발주 관리");
        return "buyer/order/list";
    }
}
