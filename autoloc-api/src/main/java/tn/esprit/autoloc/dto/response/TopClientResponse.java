package tn.esprit.autoloc.dto.response;

public record TopClientResponse(
        Long clientId,
        String nom,
        String prenom,
        Long nombreReservations) {
}
