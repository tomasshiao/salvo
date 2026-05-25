package com.codeoftheweb.salvo;

import com.codeoftheweb.salvo.config.GameConfig;
import com.codeoftheweb.salvo.model.Game;
import com.codeoftheweb.salvo.model.GamePlayer;
import com.codeoftheweb.salvo.model.Player;
import com.codeoftheweb.salvo.model.Salvo;
import com.codeoftheweb.salvo.model.Score;
import com.codeoftheweb.salvo.model.Ship;
import com.codeoftheweb.salvo.repositories.GamePlayerRepository;
import com.codeoftheweb.salvo.repositories.GameRepository;
import com.codeoftheweb.salvo.repositories.PlayerRepository;
import com.codeoftheweb.salvo.repositories.SalvoRepository;
import com.codeoftheweb.salvo.repositories.ScoreRepository;
import com.codeoftheweb.salvo.repositories.ShipRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.jmx.JmxAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@ComponentScan(basePackages = {"com.codeoftheweb.salvo"})
@SpringBootApplication(exclude = {JmxAutoConfiguration.class})
public class SalvoApplication {

    public static void main(String[] args) {
        SpringApplication.run(SalvoApplication.class, args);
    }

    @Bean
    public PasswordEncoder passwordEncoder(){
    return PasswordEncoderFactories.createDelegatingPasswordEncoder();
     }
    @Bean
    public CommandLineRunner initData(PlayerRepository playerRepository,
                                      GameRepository gameRepository,
                                      GamePlayerRepository gamePlayerRepository,
                                      ShipRepository shipRepository,
                                      SalvoRepository salvoRepository,
                                      ScoreRepository scoreRepository){
        return(String[] arg) -> {

            Player player1 = new Player("j.bauer@ctu.gov", passwordEncoder().encode("24"));
            Player player2 = new Player("c.obrian@ctu.gov", passwordEncoder().encode("42") );
            Player player3 = new Player("kim_bauer@gmail.com", passwordEncoder().encode("kb"));
            Player player4 = new Player("t.almeida@ctu.gov", passwordEncoder().encode("mole"));
            playerRepository.save(player1);
            playerRepository.save(player2);
            playerRepository.save(player3);
            playerRepository.save(player4);


            Date date1 = new Date();
            Date date2 = Date.from(date1.toInstant().plusSeconds(3600));
            Date date3 = Date.from(date2.toInstant().plusSeconds(3600));
            Game game1 = new Game(date1);
            Game game2 = new Game(date2);
            Game game3 = new Game(date3);
            gameRepository.save(game1);
            gameRepository.save(game2);
            gameRepository.save(game3);

            GamePlayer gamePlayer1 = new GamePlayer(player1, game1);
            GamePlayer gamePlayer2 = new GamePlayer(player2, game1);
            GamePlayer gamePlayer3 = new GamePlayer(player2, game2);
            GamePlayer gamePlayer4 = new GamePlayer(player4, game2);
            GamePlayer gamePlayer5 = new GamePlayer(player1, game3);
            GamePlayer gamePlayer6 = new GamePlayer(player3, game3);
            gamePlayerRepository.save(gamePlayer1);
            gamePlayerRepository.save(gamePlayer2);
            gamePlayerRepository.save(gamePlayer3);
            gamePlayerRepository.save(gamePlayer4);
            gamePlayerRepository.save(gamePlayer5);
            gamePlayerRepository.save(gamePlayer6);

            List<String> shipL1 = new LinkedList<>(Arrays.asList("H2","H3","H4"));
            List<String> shipL2 = new LinkedList<>(Arrays.asList("E1","F1","G1"));
            List<String> shipL3 = new LinkedList<>(Arrays.asList("B4","B5"));
            List<String> shipL4 = new LinkedList<>(Arrays.asList("B5","C5","D5"));
            List<String> shipL5 = new LinkedList<>(Arrays.asList("F1","F2"));
            Ship ship1 = new Ship(GameConfig.SHIP_TYPE.DESTROYER.getName(),shipL1,gamePlayer1);
            Ship ship2 = new Ship(GameConfig.SHIP_TYPE.SUBMARINE.getName(),shipL2,gamePlayer1);
            Ship ship3 = new Ship(GameConfig.SHIP_TYPE.PATROL_BOAT.getName(),shipL3,gamePlayer1);
            Ship ship4 = new Ship(GameConfig.SHIP_TYPE.DESTROYER.getName(),shipL4,gamePlayer2);
            Ship ship5 = new Ship(GameConfig.SHIP_TYPE.DESTROYER.getName(),shipL5,gamePlayer2);

            shipRepository.saveAll(Objects.requireNonNull(Arrays.asList(ship1,ship2,ship3,ship4,ship5)));

            Set<String> salvoL1 = new HashSet<>(Arrays.asList("H2","H3","H4"));
            Set<String> salvoL2 = new HashSet<>(Arrays.asList("E1","F1","G1"));
            Set<String> salvoL3 = new HashSet<>(Arrays.asList("B4","B5"));
            Set<String> salvoL4 = new HashSet<>(Arrays.asList("B5","C5","D5"));
            Set<String> salvoL5 = new HashSet<>(Arrays.asList("F1","F2"));
            Salvo salvo1 = new Salvo(gamePlayer1,1, salvoL1);
            Salvo salvo2 = new Salvo(gamePlayer1,2, salvoL2);
            Salvo salvo3 = new Salvo(gamePlayer1,3, salvoL3);
            Salvo salvo4 = new Salvo(gamePlayer2,1, salvoL4);
            Salvo salvo5 = new Salvo(gamePlayer2,2, salvoL5);

            salvoRepository.saveAll(Objects.requireNonNull(Arrays.asList(salvo1,salvo2,salvo3,salvo4,salvo5)));

            Score score1 = new Score(GameConfig.SCORE.WIN.getValue(), game1, player1);
            Score score2 = new Score(GameConfig.SCORE.LOSS.getValue(), game1, player2);
            Score score3 = new Score(GameConfig.SCORE.WIN.getValue(), game2, player4);
            Score score4 = new Score(GameConfig.SCORE.LOSS.getValue(), game2, player2);
            Score score5 = new Score(GameConfig.SCORE.TIE.getValue(), game3, player1);
            Score score6 = new Score(GameConfig.SCORE.TIE.getValue(), game3, player3);

            scoreRepository.save(score1);
            scoreRepository.save(score2);
            scoreRepository.save(score3);
            scoreRepository.save(score4);
            scoreRepository.save(score5);
            scoreRepository.save(score6);
        };
    }

}

