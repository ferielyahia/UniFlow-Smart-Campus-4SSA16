package com.uniflow.campuslife.Exceptions;

import feign.FeignException;
import feign.RetryableException;
import feign.codec.DecodeException;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Étudiant ou salle introuvable dans le service distant → 404
    @ExceptionHandler(FeignException.NotFound.class)
    public ResponseEntity<String> notFound(FeignException.NotFound e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Ressource introuvable dans le service distant (étudiant ou salle)");
    }

    // Salle déjà réservée sur ce créneau → 409
    @ExceptionHandler(FeignException.Conflict.class)
    public ResponseEntity<String> conflict(FeignException.Conflict e) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body("Salle déjà réservée sur ce créneau : événement non publié");
    }

    // Données refusées par le service distant → 400
    @ExceptionHandler(FeignException.BadRequest.class)
    public ResponseEntity<String> badRequest(FeignException.BadRequest e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("Données refusées par le service distant");
    }

    // Réponse JSON illisible pour le DTO → 502
    @ExceptionHandler(DecodeException.class)
    public ResponseEntity<String> badGateway(DecodeException e) {
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                .body("Réponse du service distant illisible");
    }

    // Service arrêté ou absent d'Eureka → 503
    @ExceptionHandler({RetryableException.class, FeignException.class})
    public ResponseEntity<String> unavailable(Exception e) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body("Service distant indisponible");
    }

    // Événement ou inscription introuvable dans Campus Life → 404
    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<String> localNotFound(EntityNotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
    }

    // Règles métier (400, 409)
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<String> business(ResponseStatusException e) {
        return ResponseEntity.status(e.getStatusCode()).body(e.getReason());
    }
}