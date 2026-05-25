package com.codeoftheweb.salvo.controller;

import com.codeoftheweb.salvo.auth.AuthUtils;
import com.codeoftheweb.salvo.config.GameConfig;
import com.codeoftheweb.salvo.exception.BadRequestException;
import com.codeoftheweb.salvo.exception.ConflictException;
import com.codeoftheweb.salvo.exception.NotFoundException;
import com.codeoftheweb.salvo.exception.UnauthorizedException;
import com.codeoftheweb.salvo.model.Game;
import com.codeoftheweb.salvo.model.GamePlayer;
import com.codeoftheweb.salvo.model.Player;
import com.codeoftheweb.salvo.repositories.GamePlayerRepository;
import com.codeoftheweb.salvo.repositories.GameRepository;
import com.codeoftheweb.salvo.repositories.PlayerRepository;
import com.codeoftheweb.salvo.utils.Labels;
import com.codeoftheweb.salvo.utils.Utils;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class GameController {
    private final GameRepository gameRepository;
    private final GamePlayerRepository gamePlayerRepository;
    private final PlayerRepository playerRepository;
    private final PasswordEncoder passwordEncoder;

    public GameController(
        GameRepository gameRepository,
        GamePlayerRepository gamePlayerRepository,
        PlayerRepository playerRepository,
        PasswordEncoder passwordEncoder
    ) {
        this.gameRepository = gameRepository;
        this.gamePlayerRepository = gamePlayerRepository;
        this.playerRepository = playerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @RequestMapping("/games")
    public Map<String, Object> getGamesList(Authentication authentication) {
        Map<String, Object> dto = new LinkedHashMap<>();
        if (!AuthUtils.isGuest(authentication)) {
            Player player = playerRepository.findByUserName(authentication.getName());
            dto.put("player", player.toDTO());
        } else {
            dto.put("player", Labels.GUEST);
        }

        dto.put("games", gameRepository
                .findAll()
                .stream()
                .map(Game::toDTO)
                .toList());

        return dto;
    }

    @RequestMapping("/leaderboard")
    public List<Map<String, Object>> getLeaderboard() {
        return playerRepository.findAll()
                .stream()
                .map(Player::leaderboardDTO)
                .toList();
    }

    @PostMapping(path = "/players")
    public ResponseEntity<String> register(
            @RequestParam String userName, @RequestParam String password) {

        if (userName.isEmpty() || password.isEmpty()) {
            throw new BadRequestException("registry_invalid_fields", Labels.REGISTRY_INVALID_FIELDS);
        }

        if (playerRepository.findByUserName(userName) != null) {
            throw new ConflictException("registry_username_taken", Labels.REGISTRY_USERNAME_TAKEN);
        }

        playerRepository.save(new Player(userName, passwordEncoder.encode(password)));
        return new ResponseEntity<>(HttpStatus.CREATED);
    }

    @PostMapping(path = "/games")
    public ResponseEntity<Map<String, Object>> createGame(Authentication authentication) {
        if (AuthUtils.isGuest(authentication)) {
            throw new UnauthorizedException("guest_cannot_create_game", Labels.GUEST_CANNOT_CREATE_GAME);
        }

        Game game = gameRepository.save(new Game());
        Player player = playerRepository.findByUserName(authentication.getName());
        GamePlayer gamePlayer = gamePlayerRepository.save(new GamePlayer(player, game));
        return new ResponseEntity<>(Utils.makeMap("gpid", gamePlayer.getId()), HttpStatus.CREATED);
    }

    @PostMapping(path = "/games/{id}/players")
    public ResponseEntity<Map<String, Object>> joinGame(
        @org.springframework.lang.NonNull @org.springframework.web.bind.annotation.PathVariable Long id,
        Authentication authentication
    ) {
        
        if (AuthUtils.isGuest(authentication)) {
            throw new UnauthorizedException("guest_joining_game", Labels.GUEST_JOINING_GAME);
        }
        
        Game game = gameRepository.findById(id)
            .orElseThrow(() -> new NotFoundException(
                "game_not_found",
                Labels.INEXISTENT_GAME
            ));
        if (game.getGamePlayers().size() == GameConfig.MAX_PLAYERS) {
            throw new ConflictException("game_full", Labels.GAME_FULL);
        }

        if (game.getGamePlayers().stream()
            .map(gamePlayer -> gamePlayer.getPlayer().getUserName())
            .toList()
            .contains(authentication.getName())) {
            throw new ConflictException("self_against_self", Labels.SELF_AGAINST_SELF);
        }

        Player player = playerRepository.findByUserName(authentication.getName());
        GamePlayer gamePlayer = new GamePlayer(player, game);
        gamePlayerRepository.save(gamePlayer);

        return new ResponseEntity<>(Utils.makeMap("gpid", gamePlayer.getId()), HttpStatus.CREATED);
    }
}
