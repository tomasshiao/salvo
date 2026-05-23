package com.codeoftheweb.salvo.model;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;

import java.time.Instant;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

@Entity
public class Game {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO, generator = "native")

    private Long id;
    private Instant creationDate;

    @OneToMany(mappedBy = "game", fetch = FetchType.LAZY)
    private Set<GamePlayer> gamePlayers;

    @OneToMany(mappedBy = "game", fetch = FetchType.LAZY)
    private Set<Score> scores;

    public Game() {
    }

    public Game(Date creationDate) {
        this.creationDate = creationDate.toInstant();
    }

    public Long getId() {
        return id;
    }

    public Date getCreationDate() {
        return Date.from(creationDate);
    }

    public Set<GamePlayer> getGamePlayers() {
        return  gamePlayers;
    }

    public Set<Score> getScores() {
        return scores;
    }

    public Map<String, Object> toDTO(){
        Map<String, Object> dto = new LinkedHashMap<>();
        dto.put("id", this.getId());
        dto.put("creationDate",this.getCreationDate());
        dto.put("gamePlayers", this.getGamePlayers().stream().map(GamePlayer::toDTO));
        return dto;
    }

}
