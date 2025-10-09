package com.algaworks.algaposts.post.service.domain.repository;

import com.algaworks.algaposts.post.service.domain.model.PostEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface PostRepository extends JpaRepository<PostEntity, UUID> {
}
