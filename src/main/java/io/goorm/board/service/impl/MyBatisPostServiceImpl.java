package io.goorm.board.service.impl;

import io.goorm.board.entity.Post;
import io.goorm.board.exception.PostNotFoundException;
import io.goorm.board.mapper.PostMapper;
import io.goorm.board.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service("postServiceMyBatis")
@Profile("mybatis")
@RequiredArgsConstructor
public class MyBatisPostServiceImpl implements PostService {

    private final PostMapper postMapper;

    // 전체 게시글 조회
    public List<Post> findAll() {
        return postMapper.findAll();
    }

    // SEQ로 게시글 조회
    public Post findBySeq(Long seq) {
        return postMapper.findById(seq)
                .orElseThrow(() -> new PostNotFoundException(seq));
    }

    // 게시글 저장
    @Transactional
    public Post save(Post post) {
        if (post.getSeq() == null) {
            postMapper.insert(post);
        } else {
            postMapper.update(post);
        }
        return post;
    }

    // 게시글 수정
    @Transactional
    public Post update(Long seq, Post updatePost) {
        Post post = findBySeq(seq);
        post.setTitle(updatePost.getTitle());
        post.setContent(updatePost.getContent());
        
        postMapper.update(post);
        return post;
    }

    // 게시글 삭제
    @Transactional
    public void delete(Long seq) {
        // 삭제 전 게시글 존재 여부 확인
        Post post = findBySeq(seq);  // 없으면 PostNotFoundException 발생
        postMapper.deleteById(seq);
    }
}