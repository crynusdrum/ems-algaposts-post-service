package com.algaworks.algaposts.post.service.domain.service;

import com.algaworks.algaposts.post.service.api.model.PostInput;
import com.algaworks.algaposts.post.service.api.model.PostOutput;
import com.algaworks.algaposts.post.service.api.model.PostProcessingResultMessage;
import com.algaworks.algaposts.post.service.api.model.PostSummaryOutput;
import com.algaworks.algaposts.post.service.domain.model.PostEntity;
import com.algaworks.algaposts.post.service.domain.repository.PostRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.java.Log;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.UUID;
import java.util.stream.Collectors;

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
                .wordCount(postEntity.getWordCount())
                .calculatedValue(postEntity.getCalculatedValue())
                .build();
    }

    public Page<PostSummaryOutput> retrievePosts(Pageable pageable) {

        Page<PostEntity> postEntityList = postRepository.findAll(pageable);
        return postEntityList.map(this::convertToSummaryOutput);

    }

    private PostSummaryOutput convertToSummaryOutput(PostEntity postEntity){
        return PostSummaryOutput.builder()
                .id(postEntity.getId().toString())
                .title(postEntity.getTitle())
                .summary(getFirstLines(postEntity.getBody(), 3))
                .author(postEntity.getAuthor())
                .build();
    }

    private static String getFirstLines(String body, int numLines) {
        return Arrays.stream(body.split("\\n")).limit(numLines).collect(Collectors.joining("\n"));
    }

    public PostOutput retrievePost(UUID postId) {
        PostEntity postEntity = postRepository.findById(postId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return convertToModel(postEntity);
    }


    @Transactional
    public void updateValuePost(PostProcessingResultMessage postProcessingResultMessage) {
    }





}
