package io.goorm.board.controller;


import io.goorm.board.entity.Post;
import io.goorm.board.entity.User;
import io.goorm.board.exception.AccessDeniedException;
import io.goorm.board.service.PostService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Slf4j
@Controller
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;
    private final MessageSource messageSource;
    private final LocaleResolver localeResolver;

    @GetMapping("/")
    public String home() {
        return "index"; // templates/index.html을 찾아서 렌더링
    }

    @GetMapping("/posts")
    public String list(Model model) {
        log.debug("게시글 목록 요청 - /posts");
        List<Post> posts = postService.findAll();
        log.debug("게시글 {} 개 조회 완료", posts.size());

        model.addAttribute("posts", posts);
        return "post/list";
    }

    @GetMapping("/posts/{seq}")
    public String show(@PathVariable Long seq, Model model) {
        Post post = postService.findBySeq(seq);
        model.addAttribute("post", post);
        return "post/show";
    }

    @GetMapping("/posts/new")
    public String createForm(Model model) {
        model.addAttribute("post", new Post());
        return "post/form"; // templates/post/form.html
    }

    @GetMapping("/posts/{seq}/edit")
    public String editForm(@PathVariable Long seq,
                           @AuthenticationPrincipal User user, Model model) {

        Post post = postService.findBySeq(seq);

        // 본인 글이 아니면 접근 거부
        if (!post.getAuthor().getUserSeq().equals(user.getUserSeq())) {
            throw new AccessDeniedException("본인이 작성한 글만 수정할 수 있습니다.");
        }

        model.addAttribute("post", post);
        return "post/form"; // templates/post/form.html
    }

    @PostMapping("/posts")
    public String create(@Valid @ModelAttribute Post post, BindingResult bindingResult,
                         @AuthenticationPrincipal User user, RedirectAttributes redirectAttributes) {

        if (user == null) {
            return "redirect:/auth/login";
        }

        if(bindingResult.hasErrors()) {
            return "post/form";
        }

        post.setAuthor(user);

        postService.save(post);
        redirectAttributes.addFlashAttribute("flashMessage", "flash.post.created");

        return "redirect:/posts/" + post.getSeq();
    }

    @PostMapping("/posts/{seq}")
    public String update(@PathVariable Long seq,
                         @Valid @ModelAttribute  Post post,
                         BindingResult bindingResult,
                         @AuthenticationPrincipal User user,
                         RedirectAttributes redirectAttributes) {


        if(bindingResult.hasErrors()) {
            post.setSeq(seq);
            return "post/form";
        }

        postService.update(seq, post);
        redirectAttributes.addFlashAttribute("flashMessage", "flash.post.updated");

        return "redirect:/posts/" + seq;
    }

    @PostMapping("/posts/{seq}/delete")
    public String delete(@PathVariable Long seq, @AuthenticationPrincipal User user,
                         RedirectAttributes redirectAttributes) {

        postService.delete(seq);
        redirectAttributes.addFlashAttribute("flashMessage", "flash.post.deleted");
        return "redirect:/posts";
    }

}
