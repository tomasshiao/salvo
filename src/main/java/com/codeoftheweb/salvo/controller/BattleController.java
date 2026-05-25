package com.codeoftheweb.salvo.controller;

import com.codeoftheweb.salvo.auth.AuthUtils;
import com.codeoftheweb.salvo.config.GameConfig;
import com.codeoftheweb.salvo.exception.BadRequestException;
import com.codeoftheweb.salvo.exception.ConflictException;
import com.codeoftheweb.salvo.exception.ForbiddenException;
import com.codeoftheweb.salvo.exception.NotFoundException;
import com.codeoftheweb.salvo.exception.UnauthorizedException;
import com.codeoftheweb.salvo.model.GamePlayer;
import com.codeoftheweb.salvo.model.Salvo;
import com.codeoftheweb.salvo.model.Ship;
import com.codeoftheweb.salvo.repositories.GamePlayerRepository;
import com.codeoftheweb.salvo.repositories.SalvoRepository;
import com.codeoftheweb.salvo.repositories.ShipRepository;
import com.codeoftheweb.salvo.requestdtos.SalvoInput;
import com.codeoftheweb.salvo.utils.Labels;
import com.codeoftheweb.salvo.utils.Utils;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api")
public class BattleController {
    private final GamePlayerRepository gamePlayerRepository;
    private final ShipRepository shipRepository;
    private final SalvoRepository salvoRepository;

    public BattleController(
        GamePlayerRepository gamePlayerRepository,
        ShipRepository shipRepository,
        SalvoRepository salvoRepository
    ) {
        this.gamePlayerRepository = gamePlayerRepository;
        this.shipRepository = shipRepository;
        this.salvoRepository = salvoRepository;
    }

    @PostMapping(path = "/games/players/{gpid}/ships")
    public ResponseEntity<Map<String, Object>> placedShips(
        @NonNull @PathVariable Long gpid,
        Authentication authentication,
        @RequestBody Iterable<Ship> ships
    ) {
        GamePlayer gamePlayer = requireGamePlayer(gpid);
        requireAuthenticated(authentication);
        requireOwner(authentication, gamePlayer);
        requireNoShips(gamePlayer);

        ships.forEach(ship -> shipRepository.save(
            new Ship(ship.getShipType(), ship.getShipLocation(), gamePlayer)
        ));

        return new ResponseEntity<>(Utils.makeMap(Labels.SUCCESS, Labels.SHIPS_PLACED), HttpStatus.CREATED);
    }

    @PostMapping(path = "/games/players/{gpid}/salvoes")
    public ResponseEntity<Map<String, Object>> firedSalvoes(
        @NonNull @PathVariable Long gpid,
        Authentication authentication,
        @RequestBody SalvoInput salvoInput
    ) {
        GamePlayer gamePlayer = requireGamePlayer(gpid);
        requireAuthenticated(authentication);
        requireOwner(authentication, gamePlayer);
        requireOpponent(gamePlayer);
        requireValidSalvo(salvoInput);
        requireTurn(gamePlayer, salvoInput);

        salvoRepository.save(Objects.requireNonNull(createSalvo(gamePlayer, salvoInput)));
        return new ResponseEntity<>(Utils.makeMap(Labels.SUCCESS, Labels.SALVOES_FIRED), HttpStatus.CREATED);
    }

    private GamePlayer requireGamePlayer(@NonNull Long gpid) {
        return gamePlayerRepository.findById(gpid)
            .orElseThrow(() -> new NotFoundException("game_player_not_found", Labels.NO_GAME_PLAYER));
    }

    private static void requireAuthenticated(Authentication authentication) {
        if (AuthUtils.isGuest(authentication)) {
            throw new UnauthorizedException("authentication_required", Labels.ACCESS_DENIED);
        }
    }

    private static void requireOwner(Authentication authentication, GamePlayer gamePlayer) {
        if (!(gamePlayer.getPlayer().getUserName().equals(authentication.getName()))) {
            throw new ForbiddenException("not_your_game", Labels.NOT_YOUR_GAME);
        }
    }

    private static void requireNoShips(GamePlayer gamePlayer) {
        if (!(gamePlayer.getShips().isEmpty())) {
            throw new ConflictException("ships_already_placed", Labels.SHIPS_ALREADY_PLACED);
        }
    }

    private static void requireOpponent(GamePlayer gamePlayer) {
        boolean hasOpponent = gamePlayer.getGame().getGamePlayers().stream()
            .anyMatch(other -> !(other.getId().equals(gamePlayer.getId())));
        if (!hasOpponent) {
            throw new NotFoundException("no_opponent", Labels.NO_OPPONENT);
        }
    }

    private static void requireValidSalvo(SalvoInput salvoInput) {
        if (salvoInput.getSalvoLocation().size() < GameConfig.MAX_SHIPS) {
            throw new BadRequestException("invalid_salvo", Labels.WHO_ARE_YOU);
        }
    }

    private static void requireTurn(GamePlayer gamePlayer, SalvoInput salvoInput) {
        Salvo salvo = createSalvo(gamePlayer, salvoInput);
        if (isThisPlayersTurn(salvo, gamePlayer.getSalvoes())) {
            throw new ConflictException("not_your_turn", Labels.NOT_YOUR_TURN);
        }
    }

    private static Salvo createSalvo(GamePlayer gamePlayer, SalvoInput salvoInput) {
        return new Salvo(
            gamePlayer,
            gamePlayer.getSalvoes().size() + 1,
            salvoInput.getSalvoLocation()
        );
    }

    private static boolean isThisPlayersTurn(Salvo newSalvo, Set<Salvo> playersSalvoes) {
        boolean isPlayersTurn = false;
        for (Salvo salvo : playersSalvoes) {
            if (salvo.getTurnNumber() == newSalvo.getTurnNumber()) {
                isPlayersTurn = true;
            }
        }
        return isPlayersTurn;
    }
}
