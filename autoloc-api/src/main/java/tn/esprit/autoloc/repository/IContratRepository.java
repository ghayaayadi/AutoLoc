package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Contrat;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface IContratRepository extends JpaRepository<Contrat, Long> {

    /** Contrats valides dont la reservation se termine entre deux dates (bornes incluses). */
    @Query("""
            select c from Contrat c
            where c.valide = true
              and c.reservation.dateFin between :debut and :fin
            """)
    List<Contrat> findValidesArrivantAEcheance(@Param("debut") LocalDate debut,
                                               @Param("fin") LocalDate fin);
}