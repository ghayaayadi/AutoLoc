package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Contrat;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.dto.response.ChiffreAffairesAgenceResponse;

public interface IContratRepository extends JpaRepository<Contrat, Long> {

    List<Contrat> findByReservation_Client_NomIgnoreCaseAndReservation_Client_PrenomIgnoreCase(
            String nom, String prenom);

    @Query("""
            select new tn.esprit.autoloc.dto.response.ChiffreAffairesAgenceResponse(
                a.idAgence, a.nom, sum(c.montantTotal))
            from Contrat c
            join c.reservation r
            join r.vehicule v
            join v.agence a
            group by a.idAgence, a.nom
            order by sum(c.montantTotal) desc
            """)
    List<ChiffreAffairesAgenceResponse> chiffreAffairesParAgence();

    /** Contrats valides dont la reservation se termine entre deux dates (bornes incluses). */
    @Query("""
            select c from Contrat c
            where c.valide = true
              and c.reservation.dateFin between :debut and :fin
            """)
    List<Contrat> findValidesArrivantAEcheance(@Param("debut") LocalDate debut,
                                               @Param("fin") LocalDate fin);
}