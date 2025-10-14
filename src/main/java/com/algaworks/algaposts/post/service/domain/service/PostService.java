package com.algaworks.algaposts.post.service.domain.service;

import com.algaworks.algaposts.post.service.api.model.*;
import com.algaworks.algaposts.post.service.domain.model.PostEntity;
import com.algaworks.algaposts.post.service.domain.repository.PostRepository;
import com.algaworks.algaposts.post.service.infrastructure.rabbitmq.RabbitMQConfig;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@RequiredArgsConstructor
@Service
public class PostService {

    private final PostRepository postRepository;
    private final RabbitTemplate rabbitTemplate;


    @Transactional
    public PostOutput postCreate(PostInput postInput) {

        PostEntity postEntityToInsert = PostEntity.builder()
                .id(UUID.randomUUID())
                .title(postInput.getTitle())
                .body(postInput.getBody())
                .author(postInput.getAuthor())
                .build();

        PostEntity postEntity = postRepository.saveAndFlush(postEntityToInsert);

        // sending message to the text processor queue
        TextProcessorServicePostProcessingMessage textProcessorServicePostProcessingMessage = TextProcessorServicePostProcessingMessage.builder()
                .postId(postEntity.getId())
                .postBody(postEntity.getBody())
                .build();

        rabbitTemplate.convertAndSend(RabbitMQConfig.FANOUT_EXCHANGE_POST_PROCESSING, "", textProcessorServicePostProcessingMessage);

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

    /**
     *
     * @param body
     * @param linesCount
     * @return
     */
    private static String getFirstLines(String body, int linesCount) {
        if (body == null || body.isBlank()) {
            return "";
        }

        return Arrays.stream(body.split("\\r?\\n"))
                .limit(linesCount)
                .collect(Collectors.joining("\n"));
    }

    public PostOutput retrievePost(UUID postId) {
        PostEntity postEntity = postRepository.findById(postId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return convertToModel(postEntity);
    }


    @Transactional
    public void updatePostInfo(PostProcessingResultMessage postProcessingResultMessage) {

        //Armazenar o post e o resultado do processamento
        PostEntity postEntity = postRepository.findById(postProcessingResultMessage.getPostId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        postEntity.setCalculatedValue(postProcessingResultMessage.getCalculatedValue());
        postEntity.setWordCount(postProcessingResultMessage.getWordCount());

        postRepository.save(postEntity);

    }





}
