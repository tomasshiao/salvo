package com.codeoftheweb.salvo.model;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import com.codeoftheweb.salvo.config.GameConfig;

@Entity
public class Player {
   @Id
   @GeneratedValue(strategy = GenerationType.AUTO, generator = "native")

    private Long id;
    private String userName;

    @OneToMany(mappedBy = "player", fetch = FetchType.LAZY)
    private Set<GamePlayer> gamePlayers = new LinkedHashSet<>();

    @OneToMany(mappedBy = "player", fetch = FetchType.LAZY)
    private Set<Score> scores = new LinkedHashSet<>();


    private String password;


    public Player() {
    }

    public Player(String userName, String password) {
        this.userName = userName;
        this.password = password;
    }

    public Long getId() {
        return id;
    }

    public String getUserName() {
        return userName;
    }

    public String getPassword(){return password;}

    public Set<GamePlayer> getGamePlayers() {
        return gamePlayers.stream()
                .collect(Collectors.toSet());
    }

    public Set<Score> getScores() {
        return scores.stream()
                .collect(Collectors.toSet());
    }

    public Set<Score> getWins() {
        return getScores()
                .stream()
                .filter(score -> Double.compare(
                    score.getPlayerScore(),
                    GameConfig.SCORE.WIN.getValue()
                ) == 0)
                .collect(Collectors.toSet());
    }

    public Set<Score> getTies() {
        return getScores()
                .stream()
                .filter(score -> Double.compare(
                    score.getPlayerScore(),
                    GameConfig.SCORE.TIE.getValue()
                ) == 0)
                .collect(Collectors.toSet());
    }

    public Set<Score> getLosses() {
        return getScores()
                .stream()
                .filter(score -> Double.compare(
                    score.getPlayerScore(),
                    GameConfig.SCORE.LOSS.getValue()
                ) == 0)
                .collect(Collectors.toSet());
    }

    public double getTotalScore() {
        return GameConfig.SCORE.TIE.getValue() * getTies().size() + GameConfig.SCORE.WIN.getValue() * getWins().size();
    }

    public Map<String, Object> toDTO(){
        Map<String, Object> dto = new LinkedHashMap<>();
        dto.put("id", this.getId());
        dto.put("email",this.getUserName());
        return dto;
    }

    public Map<String, Object> leaderboardDTO(){
        Map<String, Object> dto = new LinkedHashMap<>();
        dto.put("id", this.getId());
        dto.put("username", this.getUserName());
        dto.put("games", this.getScores().size());
        dto.put("total", this.getTotalScore());
        dto.put("wins", this.getWins().size());
        dto.put("ties", this.getTies().size());
        dto.put("losses", this.getLosses().size());
        return dto;
    }
}
