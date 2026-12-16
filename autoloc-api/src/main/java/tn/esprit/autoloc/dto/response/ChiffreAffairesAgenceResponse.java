package tn.esprit.autoloc.dto.response;

import java.math.BigDecimal;

public record ChiffreAffairesAgenceResponse(
        Long agenceId,
        String agenceNom,
        BigDecimal chiffreAffaires) {
}
