package com.algaworks.algaposts.post.service.domain.service;

import com.algaworks.algaposts.post.service.api.model.PostInput;
import com.algaworks.algaposts.post.service.api.model.PostOutput;
import com.algaworks.algaposts.post.service.domain.model.PostEntity;
import com.algaworks.algaposts.post.service.domain.repository.PostRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.java.Log;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Log
@RequiredArgsConstructor
@Service
public class PostService {

    private final PostRepository postRepository;


    @Transactional
    public PostOutput postCreate(PostInput postInput) {

        PostEntity postEntityToInsert = PostEntity.builder()
                .id(UUID.randomUUID())
                .title(postInput.getTitle())
                .body(postInput.getBody())
                .author(postInput.getAuthor())
                .build();

        PostEntity postEntity = postRepository.saveAndFlush(postEntityToInsert);

        return convertToModel(postEntity);


    }

    private PostOutput convertToModel(PostEntity postEntity) {

        return PostOutput.builder()
                .id(postEntity.getId().toString())
                .title(postEntity.getTitle())
                .body(postEntity.getBody())
                .author(postEntity.getAuthor())
                .build();
    }
}
