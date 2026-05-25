package com.codeoftheweb.salvo.controller;

import com.codeoftheweb.salvo.exception.ForbiddenException;
import com.codeoftheweb.salvo.exception.NotFoundException;
import com.codeoftheweb.salvo.model.GamePlayer;
import com.codeoftheweb.salvo.model.Salvo;
import com.codeoftheweb.salvo.model.Ship;
import com.codeoftheweb.salvo.repositories.GamePlayerRepository;
import com.codeoftheweb.salvo.utils.Labels;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class GameViewController {
    private final GamePlayerRepository gamePlayerRepository;

    public GameViewController(GamePlayerRepository gamePlayerRepository) {
        this.gamePlayerRepository = gamePlayerRepository;
    }

    @RequestMapping("/game_view/{id}")
    public ResponseEntity<Object> getGameView(@NonNull @PathVariable Long id, Principal authentication) {
        GamePlayer gamePlayer = gamePlayerRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("game_player_not_found", Labels.NO_GAME_PLAYER));

        if (!(gamePlayer.getPlayer().getUserName().equals(authentication.getName()))) {
            throw new ForbiddenException("not_your_game", Labels.NOT_YOUR_GAME);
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

    private static List<Object> getShipsList(Set<Ship> ships) {
        return ships
                .stream()
                .map(Ship::toDTO)
                .collect(Collectors.toList());
    }
}
