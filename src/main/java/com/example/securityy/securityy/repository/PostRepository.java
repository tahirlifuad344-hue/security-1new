package com.example.securityy.securityy.repository;

import com.example.securityy.securityy.entity.Post;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PostRepository extends JpaRepository<Post, Long> {
    List<Post> findAllByOrderByIdAsc();
}
