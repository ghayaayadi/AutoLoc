package tn.esprit.autoloc.service.impl;

import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.repository.IContratRepository;

/**
 * Atelier 8 - Question 1.
 * Tous les jours de la semaine (lundi a vendredi) a 7h00, identifie les contrats
 * dont la reservation se termine dans les 48 heures.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ContratEcheanceSchedulerService {

    private final IContratRepository contratRepository;

    // secondes minutes heures jour-du-mois mois jour-de-la-semaine
    @Scheduled(cron = "0 0 7 * * MON-FRI")
    @Transactional(readOnly = true)
    public void identifierContratsArrivantAEcheance() {
        LocalDate aujourdhui = LocalDate.now();
        LocalDate limite = aujourdhui.plusDays(2); // 48 heures

        List<Contrat> contrats = contratRepository.findValidesArrivantAEcheance(aujourdhui, limite);

        if (contrats.isEmpty()) {
            log.info("Aucun contrat n'arrive a echeance d'ici le {}", limite);
            return;
        }
        log.info("{} contrat(s) arrivent a echeance d'ici le {} :", contrats.size(), limite);
        contrats.forEach(c -> log.info(" - Contrat n°{} (reservation n°{}) : fin le {}",
                c.getIdContrat(),
                c.getReservation().getIdReservation(),
                c.getReservation().getDateFin()));
    }
}
