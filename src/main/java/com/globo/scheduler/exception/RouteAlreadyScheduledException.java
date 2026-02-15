package com.globo.scheduler.exception;

public class RouteAlreadyScheduledException extends RuntimeException {
    public RouteAlreadyScheduledException(String url) {
        super("Já existe um agendamento para a rota: " + url);
    }
}
