package com.codeoftheweb.salvo.model;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;

import java.time.Instant;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.LinkedHashMap;

@Entity
public class GamePlayer {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO, generator = "native")

    private Long id;
    private Instant joinTime;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="game_id")
    private Game game;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="player_id")
    private Player player;


    @OneToMany(mappedBy = "gamePlayer", fetch = FetchType.LAZY)
    private Set<Ship> ships = new HashSet<>();

    @OneToMany(mappedBy = "gamePlayer", fetch = FetchType.LAZY)
    private Set<Salvo> salvoes = new HashSet<>();

    public GamePlayer() { }

    public GamePlayer (Player player, Game game) {
        this.player = player;
        this.game = game;
        this.joinTime = Instant.now();
    }

    @JsonIgnore
    public Game getGame(){ return game; }
    @JsonIgnore
    public Player getPlayer() {
        return player;
    }
    @JsonIgnore
    public Set<Ship> getShips(){
        return ships.stream()
                    .collect(Collectors.toSet());
    }
    @JsonIgnore
    public Set<Salvo> getSalvoes(){
        return salvoes.stream()
                    .collect(Collectors.toSet());
    }


    public Long getId(){
        return id;
    }

    public Instant getJoinTime(){
        return joinTime;
    }

    public Map<String, Object> toDTO(){
        GamePlayer opponent = this.getOpponent();
        Map<String, Object> dto = new LinkedHashMap<>();
        dto.put("gpid", this.getId());
        dto.put("player", this.getPlayer().toDTO());
        dto.put("joinTime", this.getJoinTime());
        dto.put("hasShips", this.hasShips());
        dto.put("opponent", opponent != null ? opponent.getPlayer().toDTO() : null);
        return dto;
    }

   private boolean hasShips(){
       return !(this.getShips().isEmpty());
   }

   public GamePlayer getOpponent(){
        return this.getGame()
                    .getGamePlayers()
                    .stream()
                    .filter(oponente -> !(this.getId().equals(oponente.getId())))
                    .findFirst()
                    .orElse(null);
   }
}
