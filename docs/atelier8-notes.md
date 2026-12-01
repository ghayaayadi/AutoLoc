# Atelier 8 — Scheduler

Projet : AutoLoc (`autoloc-api`) — Auteur : Ghaya Ayadi

## Mise en place
- `@EnableScheduling` sur `AutolocApplication` (sans lui, les `@Scheduled` sont ignorees).
- Les methodes `@Scheduled` n'ont ni parametre ni valeur de retour.

## Format cron Spring (6 champs)
`seconde minute heure jour-du-mois mois jour-de-la-semaine`

| Service | Cron | Signification |
|---|---|---|
| `ContratEcheanceSchedulerService` | `0 0 7 * * MON-FRI` | 7h00, du lundi au vendredi |
| `VehiculeSchedulerService` | `0 0 1 * * *` | 1h00, tous les jours |

## Regles
- Echeance : `reservation.dateFin` entre aujourd'hui et aujourd'hui + 2 jours, contrat `valide = true`
  (le modele `Contrat` n'a pas de date de fin propre).
- Cloture : reservations `CONFIRMEE` avec `dateFin` < aujourd'hui -> `TERMINEE` ;
  vehicule `LOUE` -> `DISPONIBLE` (un vehicule en `MAINTENANCE` n'est pas touche).
