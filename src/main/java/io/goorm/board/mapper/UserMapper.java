package io.goorm.board.mapper;

import io.goorm.board.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Optional;

@Mapper
public interface UserMapper {
    
    Optional<User> findByEmail(@Param("email") String email);
    
    Optional<User> findById(@Param("id") Long id);
    
    boolean existsByEmail(@Param("email") String email);
    
    void insert(User user);
    
    void update(User user);
    
    void deleteById(@Param("id") Long id);
}