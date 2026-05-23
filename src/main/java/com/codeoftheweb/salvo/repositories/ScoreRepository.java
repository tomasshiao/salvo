package com.codeoftheweb.salvo.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import com.codeoftheweb.salvo.model.Score;

@RepositoryRestResource
public interface ScoreRepository extends JpaRepository<Score, Long> {
}
