package tn.esprit.autoloc.repository;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
public interface IReservationRepository extends JpaRepository<Reservation, Long> {

    /** Reservations d'une periode donnee qui n'ont pas encore de contrat. */
    @Query("""
            select r from Reservation r
            where r.dateDebut = :dateDebut and r.dateFin = :dateFin
              and not exists (select c.idContrat from Contrat c where c.reservation = r)
            """)
    List<Reservation> findSansContratByPeriode(@Param("dateDebut") LocalDate dateDebut,
                                               @Param("dateFin") LocalDate dateFin);
    /** Reservations d'un statut donne dont la date de fin est strictement anterieure a une date. */
    List<Reservation> findByStatutAndDateFinBefore(StatutReservation statut, LocalDate date);
}
