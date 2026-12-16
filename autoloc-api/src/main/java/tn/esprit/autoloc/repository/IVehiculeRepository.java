package tn.esprit.autoloc.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.Vehicule;

public interface IVehiculeRepository extends JpaRepository<Vehicule, Long> {

    Optional<Vehicule> findByImmatriculation(String immatriculation);

    @Query("""
            select v from Vehicule v
            join v.agence a
            where lower(a.ville) = lower(:ville)
              and v.categorie = :categorie
              and v.statut = tn.esprit.autoloc.domain.StatutVehicule.DISPONIBLE
              and not exists (
                  select r.idReservation from Reservation r
                  where r.vehicule = v
                    and r.statut <> :statutAnnulee
                    and r.dateDebut <= :dateFin
                    and r.dateFin >= :dateDebut
              )
            """)
    List<Vehicule> findDisponiblesParVilleCategorieEtPeriode(
            @Param("ville") String ville,
            @Param("categorie") CategorieVehicule categorie,
            @Param("dateDebut") LocalDate dateDebut,
            @Param("dateFin") LocalDate dateFin,
            @Param("statutAnnulee") StatutReservation statutAnnulee);
}
