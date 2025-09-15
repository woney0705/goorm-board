package io.goorm.board.service;

import io.goorm.board.entity.Post;
import java.util.List;

public interface PostService {
    
    List<Post> findAll();
    
    Post findBySeq(Long seq);
    
    Post save(Post post);
    
    Post update(Long seq, Post updatePost);
    
    void delete(Long seq);
}