package com.example.securityy.securityy.controller;

import com.example.securityy.securityy.dto.ApiError;
import com.example.securityy.securityy.entity.Post;
import com.example.securityy.securityy.repository.PostRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/posts")
public class PostController {
    private final PostRepository postRepository;

    public PostController(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    @GetMapping
    public List<Post> getAll() {
        return postRepository.findAllByOrderByIdAsc();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        return postRepository.findById(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(404).body(new ApiError("Post tapilmadi.")));
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Post post) {
        if (!isValid(post)) {
            return ResponseEntity.badRequest().body(new ApiError("Melumatlar tamam deyil."));
        }
        return ResponseEntity.ok(postRepository.save(post));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Post updated) {
        Optional<Post> existingOpt = postRepository.findById(id);
        if (existingOpt.isEmpty()) {
            return ResponseEntity.status(404).body(new ApiError("Post tapilmadi."));
        }
        if (!isValid(updated)) {
            return ResponseEntity.badRequest().body(new ApiError("Melumatlar tamam deyil."));
        }
        Post existing = existingOpt.get();
        existing.setName(updated.getName());
        existing.setRequiredCount(updated.getRequiredCount());
        return ResponseEntity.ok(postRepository.save(existing));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        if (!postRepository.existsById(id)) {
            return ResponseEntity.status(404).body(new ApiError("Post tapilmadi."));
        }
        postRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private boolean isValid(Post post) {
        return post != null
                && post.getName() != null
                && !post.getName().isBlank()
                && post.getRequiredCount() > 0;
    }
}
