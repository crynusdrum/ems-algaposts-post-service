package com.algaworks.algaposts.post.service.api.model;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Builder
@Data
public class TextProcessorServicePostProcessingMessage {

    private UUID postId;
    private String postBody;

}
