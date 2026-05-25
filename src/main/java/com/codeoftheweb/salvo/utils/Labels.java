package com.codeoftheweb.salvo.utils;

public final class Labels {
    public static final String ERROR = "error";
    public static final String SUCCESS = "success";
    public static final String GAME_PLAYER = "gamePlayer";
    public static final String GAME = "game";
    public static final String SCORE = "score";
    public static final String PLAYER = "player";
    public static final String GUEST = "Guest";

    // Mensajes de Error
    public static final String NOT_PLAYERS_GAME = "This is not your Game!";
    public static final String REGISTRY_INVALID_FIELDS = 
        "Well, well, well, it appears there're 2 (TWO) inputs to fill in. Please and thank you.";
    public static final String REGISTRY_USERNAME_TAKEN = "Be (even more) original! This username's already taken!";
    public static final String GUEST_CANNOT_CREATE_GAME = "Hey, who's this? We need to identify you to pair you up.";
    public static final String INEXISTENT_GAME = "This game is like air resistance to physics teachers. Inexistent.";
    public static final String GUEST_JOINING_GAME = "Who're you? We'll need your ID to let you in.";
    public static final String GAME_FULL = "Too late. A few moments too late. Only two can play this game.";
    public static final String SELF_AGAINST_SELF = 
        "Either raise or get razed. You'll need to use another account if you want both in the same game.";
    public static final String ACCESS_DENIED = "Access denied. Please log in.";
    public static final String NO_GAME_PLAYER = "There's no game player.";
    public static final String NO_OPPONENT = "There's no opponent for this game.";
    public static final String NOT_YOUR_GAME = "You're not this one, get outta'ere!";
    public static final String SHIPS_ALREADY_PLACED = "Ships already placed.";
    public static final String GUEST_FIRED_SALVO = "Who TF are you, identify yourself";
    public static final String PLAYER_FIRED_SALVO_IN_OTHERS_GAME = "Mind your own business!";
    public static final String INTRUDER_ALERT = "Intruder alert!";
    public static final String WHO_ARE_YOU = "Quis eris?";
    public static final String NOT_YOUR_TURN = "Wait for your turn, you humanised impatience!";

    // Mensajes de Éxito
    public static final String SHIPS_PLACED = "Ships placed. The dies are cast.";
    public static final String SALVOES_FIRED = "FIREEEEEEEE!";

    // Global Exceptions
    public static final String VALIDATION_ERROR_CODE = "validation_error";
    public static final String MALFORMED_REQUEST_CODE = "malformed_request";
    public static final String NOT_FOUND_CODE = "not_found";
    public static final String CONFLICT_CODE = "conflict";
    public static final String ACCESS_DENIED_CODE = "access_denied";
    public static final String UNAUTHORIZED_CODE = "unauthorized";
    public static final String INTERNAL_ERROR_CODE = "internal_error";
    public static final String VALIDATION_ERROR_MSG = "Validation failed for one or more fields.";
    public static final String MALFORMED_REQUEST_MSG = "Request body is missing or malformed.";
    public static final String NOT_FOUND_MSG = "The requested resource was not found.";
    public static final String CONFLICT_MSG = "The request could not be completed because of a conflict.";
    public static final String ACCESS_DENIED_MSG = "Access denied.";
    public static final String UNAUTHORIZED_MSG = "Authentication required.";
    public static final String INTERNAL_ERROR_MSG = "An unexpected error occurred.";

    private Labels(){}
}
