package com.algaworks.algaposts.post.service.api.controller;

import com.algaworks.algaposts.post.service.api.model.PostInput;
import com.algaworks.algaposts.post.service.api.model.PostOutput;
import com.algaworks.algaposts.post.service.api.model.PostSummaryOutput;
import com.algaworks.algaposts.post.service.domain.service.PostService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RequestMapping("/api/posts")
@RequiredArgsConstructor
@RestController
public class PostController {

    private final PostService postService;

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public PostOutput commentCreate(@Valid @RequestBody PostInput postInput){

        return  postService.postCreate(postInput);
    }

    @GetMapping()
    public Page<PostSummaryOutput> retrievePosts(Pageable pageable){

        return postService.retrievePosts(pageable);
    }

    @GetMapping("/{postId}")
    public PostOutput retrievePost(@PathVariable UUID postId) {

        return postService.retrievePost(postId);
    }

}
