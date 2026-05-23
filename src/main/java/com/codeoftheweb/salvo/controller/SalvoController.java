package com.codeoftheweb.salvo.controller;

import com.codeoftheweb.salvo.auth.AuthUtils;
import com.codeoftheweb.salvo.config.GameConfig;
import com.codeoftheweb.salvo.model.Game;
import com.codeoftheweb.salvo.model.GamePlayer;
import com.codeoftheweb.salvo.model.Player;
import com.codeoftheweb.salvo.model.Salvo;
import com.codeoftheweb.salvo.model.Ship;
import com.codeoftheweb.salvo.repositories.GamePlayerRepository;
import com.codeoftheweb.salvo.repositories.GameRepository;
import com.codeoftheweb.salvo.repositories.PlayerRepository;
import com.codeoftheweb.salvo.repositories.SalvoRepository;
import com.codeoftheweb.salvo.repositories.ShipRepository;
import com.codeoftheweb.salvo.requestdtos.SalvoInput;
import com.codeoftheweb.salvo.utils.Labels;
import com.codeoftheweb.salvo.utils.Utils;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.security.Principal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Objects;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class SalvoController {
    private final GameRepository gameRepository;
    private final GamePlayerRepository gamePlayerRepository;
    private final PlayerRepository playerRepository;
    private final PasswordEncoder passwordEncoder;
    private final ShipRepository shipRepository;
    private final SalvoRepository salvoRepository;

    public SalvoController(
        GameRepository gameRepository,
        GamePlayerRepository gamePlayerRepository, PlayerRepository playerRepository,
        PasswordEncoder passwordEncoder,
        ShipRepository shipRepository,
        SalvoRepository salvoRepository
    ) {
        this.gameRepository = gameRepository;
        this.gamePlayerRepository = gamePlayerRepository;
        this.playerRepository = playerRepository;
        this.passwordEncoder = passwordEncoder;
        this.shipRepository = shipRepository;
        this.salvoRepository = salvoRepository;
    }

    @RequestMapping("/games")
    public Map<String, Object> getGamesList(Authentication authentication) {
        Map<String, Object> dto = new LinkedHashMap<>();
        if (!AuthUtils.isGuest(authentication)) {
            Player player = playerRepository.findByUserName(authentication.getName());
            dto.put("player", player.toDTO());
        } else {
            dto.put("player", "Guest");
        }

        dto.put("games", gameRepository
                .findAll()
                .stream()
                .map(Game::toDTO)
                .toList());

        return dto;
    }

    private static List<Object> getShipsList(Set<Ship> ships) {
        return ships
                .stream()
                .map(Ship::toDTO)
                .collect(Collectors.toList());
    }

    @RequestMapping("/game_view/{id}")
    public ResponseEntity<Object> getGameView(@NonNull @PathVariable Long id, Principal authentication) {
        GamePlayer gamePlayer = gamePlayerRepository.findById(id).orElse(null);
        if (gamePlayer == null) {
            return new ResponseEntity<>(Utils.makeMap(Labels.ERROR, Labels.NO_GAME_PLAYER), HttpStatus.FORBIDDEN);
        }
        Player player = playerRepository.findByUserName(authentication.getName());
        if (!(gamePlayer.getPlayer().getId().equals(player.getId()))){
            return new ResponseEntity<>(Utils.makeMap(Labels.ERROR, Labels.NOT_YOUR_GAME), HttpStatus.FORBIDDEN);
        }
        return new ResponseEntity<>(gameViewDTO(gamePlayer), HttpStatus.ACCEPTED);
    }

    private static Map<String, Object> gameViewDTO(GamePlayer gamePlayer) {
        Map<String, Object> dto = gamePlayer.getGame().toDTO();
        dto.put("ships", getShipsList(gamePlayer.getShips()));
        dto.put("salvoes", gamePlayer.getGame().getGamePlayers().stream()
                .flatMap(gp -> gp.getSalvoes()
                        .stream()
                        .map(Salvo::toDTO)
                )
                .toList()
        );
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
            return new ResponseEntity<>(
                Labels.REGISTRY_INVALID_FIELDS, 
                HttpStatus.FORBIDDEN
            );
        }

        if (playerRepository.findByUserName(userName) != null) {
            return new ResponseEntity<>(
                Labels.REGISTRY_USERNAME_TAKEN,
                HttpStatus.FORBIDDEN
            );
        }
        playerRepository.save(new Player(userName, passwordEncoder.encode(password)));
        return new ResponseEntity<>(HttpStatus.CREATED);
    }
    @PostMapping(path="/games")
    public ResponseEntity<Map<String, Object>>createGame(Authentication authentication){
        if(AuthUtils.isGuest(authentication)){
            return new ResponseEntity<>(
                Utils.makeMap(
                    Labels.ERROR,
                    Labels.GUEST_CANNOT_CREATE_GAME
                ),
                HttpStatus.FORBIDDEN
            );
        } else {
            Game game = gameRepository.save(new Game());
            Player player = playerRepository.findByUserName(authentication.getName());
            GamePlayer gamePlayer = gamePlayerRepository.save(new GamePlayer(player, game));
            return new ResponseEntity<>(Utils.makeMap("gpid", gamePlayer.getId()), HttpStatus.CREATED);
        }
    }

    @PostMapping(path = "/games/{id}/players")
    public ResponseEntity<Map<String, Object>>joinGame(@NonNull @PathVariable Long id, Authentication authentication){
        ResponseEntity<Map<String, Object>> response;
        Game game = gameRepository.findById(id).orElse(null);
        if(game == null){
            response = new ResponseEntity<>(
                Utils.makeMap(Labels.ERROR, Labels.INEXISTENT_GAME),
                HttpStatus.FORBIDDEN
            );
        } else if(AuthUtils.isGuest(authentication)){
            response = new ResponseEntity<>(
                Utils.makeMap(Labels.ERROR, Labels.GUEST_JOINING_GAME),
                HttpStatus.FORBIDDEN
            );
        } else if(game.getGamePlayers().size() == GameConfig.MAX_PLAYERS){
            response = new ResponseEntity<>(
                Utils.makeMap(Labels.ERROR, Labels.GAME_FULL),
                HttpStatus.FORBIDDEN
            );
        } else if(game.getGamePlayers().stream().map(
            gamePlayer -> gamePlayer.getPlayer().getUserName()
        ).toList().contains(authentication.getName())){
            response = new ResponseEntity<>(
                Utils.makeMap(Labels.ERROR, Labels.SELF_AGAINST_SELF),
                HttpStatus.FORBIDDEN
            );
        } else {
            Player player = playerRepository.findByUserName(authentication.getName());
            GamePlayer gamePlayer = new GamePlayer(player, game);
            gamePlayerRepository.save(gamePlayer);
            response = new ResponseEntity<>(Utils.makeMap("gpid", gamePlayer.getId()), HttpStatus.CREATED);
        }

        return response;
    }

    @PostMapping(path = "/games/players/{gpid}/ships")
    public ResponseEntity<Map<String, Object>> placedShips(
        @NonNull @PathVariable Long gpid,
        Authentication authentication,
        @RequestBody Iterable<Ship> ships
    ) {
        ResponseEntity<Map<String, Object>> response;
        GamePlayer gamePlayer = gamePlayerRepository.findById(gpid).orElse(null);
        if(AuthUtils.isGuest(authentication)){
            response = new ResponseEntity<>(
                Utils.makeMap(Labels.ERROR, Labels.ACCESS_DENIED),
                HttpStatus.UNAUTHORIZED
            );
        } else if(gamePlayer == null) {
            response = new ResponseEntity<>(
                Utils.makeMap(Labels.ERROR, Labels.NO_GAME_PLAYER),
                HttpStatus.UNAUTHORIZED
            );
        } else {
            Player player = playerRepository.findByUserName(authentication.getName());
            if(!(player.getId().equals(gamePlayer.getPlayer().getId()))){
                response = new ResponseEntity<>(
                    Utils.makeMap(
                        Labels.ERROR,
                        Labels.NOT_YOUR_GAME
                    ),
                    HttpStatus.UNAUTHORIZED
                );
            } else if(!(gamePlayer.getShips().isEmpty())){
                response = new ResponseEntity<>(
                    Utils.makeMap(Labels.ERROR, Labels.SHIPS_ALREADY_PLACED),
                    HttpStatus.FORBIDDEN
                );
            } else {
                ships.forEach(ship -> shipRepository.save(
                    new Ship(ship.getShipType(), ship.getShipLocation(), gamePlayer)
                ));
                response = new ResponseEntity<>(
                    Utils.makeMap(Labels.SUCCESS, Labels.SHIPS_PLACED),
                    HttpStatus.CREATED
                );
            }
        }

        return response;
    }

    @PostMapping(path = "/games/players/{gpid}/salvoes")
    public ResponseEntity<Map<String, Object>> firedSalvoes(
        @NonNull @PathVariable Long gpid,
        Authentication authentication,
        @RequestBody SalvoInput salvoInput
    ){
        GamePlayer gamePlayer = gamePlayerRepository.findById(gpid).orElse(null);
        ResponseEntity<Map<String, Object>> response = validateGamePlayer(gamePlayer);
        if (response == null) {
            response = validateGuest(authentication);
        }
        if (response == null) {
            response = validateOpponent(gamePlayer, gpid);
        }
        if (response == null) {
            response = validatePlayer(authentication, gamePlayer);
        }
        if (response == null) {
            response = validateSalvo(salvoInput);
        }
        if (response == null) {
            response = validateTurn(gamePlayer, salvoInput);
        }
        if (response == null) {
            Salvo salvo = createSalvo(gamePlayer, salvoInput);
            salvoRepository.save(Objects.requireNonNull(salvo));
            response = new ResponseEntity<>(
                Utils.makeMap(Labels.SUCCESS, Labels.SALVOES_FIRED),
                HttpStatus.CREATED
            );
        }

        return response;
    }

    private static ResponseEntity<Map<String, Object>> validateGamePlayer(GamePlayer gamePlayer) {
        if (gamePlayer == null) {
            return new ResponseEntity<>(
                Utils.makeMap(Labels.ERROR, Labels.NO_GAME_PLAYER),
                HttpStatus.UNAUTHORIZED
            );
        }
        return null;
    }

    private static ResponseEntity<Map<String, Object>> validateGuest(Authentication authentication) {
        if (AuthUtils.isGuest(authentication)) {
            return new ResponseEntity<>(
                Utils.makeMap(Labels.ERROR, Labels.GUEST_FIRED_SALVO),
                HttpStatus.UNAUTHORIZED
            );
        }
        return null;
    }

    private static ResponseEntity<Map<String, Object>> validateOpponent(GamePlayer gamePlayer, Long gpid) {
        GamePlayer opponent = gamePlayer.getGame()
                                        .getGamePlayers()
                                        .stream()
                                        .filter(gp -> !(gp.getId().equals(gpid)))
                                        .findFirst()
                                        .orElse(null);
        if (opponent == null) {
            return new ResponseEntity<>(
                Utils.makeMap(Labels.ERROR, Labels.NO_OPPONENT),
                HttpStatus.FORBIDDEN
            );
        }
        return null;
    }

    private ResponseEntity<Map<String, Object>> validatePlayer(
        Authentication authentication,
        GamePlayer gamePlayer
    ) {
        Player player = playerRepository.findByUserName(authentication.getName());
        if (!(player.getId().equals(gamePlayer.getPlayer().getId()))) {
            return new ResponseEntity<>(
                Utils.makeMap(
                    Labels.ERROR,
                    Labels.PLAYER_FIRED_SALVO_IN_OTHERS_GAME
                ),
                HttpStatus.FORBIDDEN
            );
        }
        return null;
    }

    private static ResponseEntity<Map<String, Object>> validateSalvo(SalvoInput salvoInput) {
        if (salvoInput.getSalvoLocation().size() < GameConfig.MAX_SHIPS) {
            return new ResponseEntity<>(
                Utils.makeMap(Labels.ERROR, Labels.WHO_ARE_YOU),
                HttpStatus.FORBIDDEN
            );
        }
        return null;
    }

    private static ResponseEntity<Map<String, Object>> validateTurn(
        GamePlayer gamePlayer,
        SalvoInput salvoInput
    ) {
        Salvo salvo = createSalvo(gamePlayer, salvoInput);
        if (isThisPlayersTurn(salvo, gamePlayer.getSalvoes())) {
            return new ResponseEntity<>(
                Utils.makeMap(Labels.ERROR, Labels.NOT_YOUR_TURN),
                HttpStatus.FORBIDDEN
            );
        }
        return null;
    }

    private static Salvo createSalvo(GamePlayer gamePlayer, SalvoInput salvoInput) {
        return new Salvo(
            gamePlayer,
            gamePlayer.getSalvoes().size() + 1,
            salvoInput.getSalvoLocation()
        );
    }

    private static boolean isThisPlayersTurn(Salvo newSalvo, Set<Salvo> playersSalvoes){
        boolean isPlayersTurn = false;
        for(Salvo salvo: playersSalvoes){
            if(salvo.getTurnNumber() == newSalvo.getTurnNumber()){
                isPlayersTurn = true;
            }
        }
        return isPlayersTurn;
    }
}
