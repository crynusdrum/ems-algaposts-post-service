package com.algaworks.algaposts.post.service.api.model;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class PostInput {

    private String title;
    private String body;
    private String author;
}
