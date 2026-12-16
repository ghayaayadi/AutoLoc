package tn.esprit.autoloc.web.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.dto.response.AgenceResponse;
import tn.esprit.autoloc.dto.response.ChiffreAffairesAgenceResponse;
import tn.esprit.autoloc.dto.response.ContratResponse;
import tn.esprit.autoloc.dto.response.ReservationResponse;
import tn.esprit.autoloc.dto.response.TopClientResponse;
import tn.esprit.autoloc.dto.response.VehiculeResponse;
import tn.esprit.autoloc.mapper.AgenceMapper;
import tn.esprit.autoloc.mapper.ContratMapper;
import tn.esprit.autoloc.mapper.ReservationMapper;
import tn.esprit.autoloc.mapper.VehiculeMapper;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

@RestController
@RequestMapping("/requetes")
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RequetesMetierController {

    private final IContratRepository contratRepository;
    private final IReservationRepository reservationRepository;
    private final IAgenceRepository agenceRepository;
    private final IVehiculeRepository vehiculeRepository;
    private final ContratMapper contratMapper;
    private final ReservationMapper reservationMapper;
    private final AgenceMapper agenceMapper;
    private final VehiculeMapper vehiculeMapper;

    @GetMapping("/contrats/client")
    public List<ContratResponse> contratsParClient(
            @RequestParam String nom,
            @RequestParam String prenom) {
        return contratRepository
                .findByReservation_Client_NomIgnoreCaseAndReservation_Client_PrenomIgnoreCase(nom, prenom)
                .stream()
                .map(contratMapper::toResponse)
                .toList();
    }

    @GetMapping("/reservations/client-vehicule")
    public List<ReservationResponse> reservationsParClientEtVehicule(
            @RequestParam Long clientId,
            @RequestParam Long vehiculeId,
            @RequestParam LocalDate dateDebut,
            @RequestParam LocalDate dateFin) {
        validerPeriode(dateDebut, dateFin);
        return reservationRepository
                .findByClient_IdClientAndVehicule_IdVehiculeAndDateFinBetweenOrderByDateFinDesc(
                        clientId, vehiculeId, dateDebut, dateFin)
                .stream()
                .map(reservationMapper::toResponse)
                .toList();
    }

    @GetMapping("/agences/contrat-superieur")
    public List<AgenceResponse> agencesAvecContratSuperieur(@RequestParam java.math.BigDecimal montant) {
        return agenceRepository
                .findDistinctByVehicules_Reservations_Contrat_MontantTotalGreaterThan(montant)
                .stream()
                .map(agenceMapper::toResponse)
                .toList();
    }

    @GetMapping("/vehicules/disponibles")
    public List<VehiculeResponse> vehiculesDisponibles(
            @RequestParam String ville,
            @RequestParam CategorieVehicule categorie,
            @RequestParam LocalDate dateDebut,
            @RequestParam LocalDate dateFin) {
        validerPeriode(dateDebut, dateFin);
        return vehiculeRepository
                .findDisponiblesParVilleCategorieEtPeriode(
                        ville, categorie, dateDebut, dateFin, StatutReservation.ANNULEE)
                .stream()
                .map(vehiculeMapper::toResponse)
                .toList();
    }

    @GetMapping("/agences/chiffre-affaires")
    public List<ChiffreAffairesAgenceResponse> chiffreAffairesParAgence() {
        return contratRepository.chiffreAffairesParAgence();
    }

    @GetMapping("/contrats/echeance")
    public List<ContratResponse> contratsEcheanceDansLesProchainesHeures(
            @RequestParam int heures) {
        if (heures <= 0) {
            throw new IllegalArgumentException("heures doit etre strictement positif");
        }
        LocalDateTime maintenant = LocalDateTime.now();
        LocalDate dateDebut = maintenant.toLocalDate();
        LocalDate dateFin = maintenant.plusHours(heures).toLocalDate().minusDays(1);
        if (dateFin.isBefore(dateDebut)) {
            return List.of();
        }
        return contratRepository.findValidesArrivantAEcheance(dateDebut, dateFin)
                .stream()
                .map(contratMapper::toResponse)
                .toList();
    }

    @GetMapping("/reservations/top-clients")
    public List<TopClientResponse> topCinqClientsParReservations() {
        return reservationRepository.topClientsParNombreReservations(PageRequest.of(0, 5));
    }

    private void validerPeriode(LocalDate dateDebut, LocalDate dateFin) {
        if (dateFin.isBefore(dateDebut)) {
            throw new IllegalArgumentException("dateFin doit etre posterieure ou egale a dateDebut");
        }
    }
}
