package com.algaworks.algaposts.post.service.infrastructure.rabbitmq;

import com.algaworks.algaposts.post.service.api.model.PostProcessingResultMessage;
import com.algaworks.algaposts.post.service.domain.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import static com.algaworks.algaposts.post.service.infrastructure.rabbitmq.RabbitMQConfig.QUEUE_POST_PROCESSING_RESULT;

@Component
@RequiredArgsConstructor
public class RabbitMQListener {

    private final PostService postService;

    @RabbitListener(queues = QUEUE_POST_PROCESSING_RESULT)
    public void handle(@Payload PostProcessingResultMessage postProcessingResultMessage) {

        // consuming the processed results from the post-service.post-processing-result.v1.q queue.
        postService.updatePostInfo(postProcessingResultMessage);
    }


}
