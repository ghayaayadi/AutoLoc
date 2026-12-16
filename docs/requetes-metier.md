# Requetes metier AutoLoc

Toutes les requetes sont accessibles sous `http://localhost:8081/api/requetes`.
La collection Postman correspondante est [requetes-metier.postman_collection.json](./postman/requetes-metier.postman_collection.json), avec l'environnement `local.postman_environment.json`.
Swagger UI est disponible sur `http://localhost:8081/api/swagger-ui/index.html`.

## Requetes keyword

| Besoin | Methode de repository | Endpoint |
|---|---|---|
| Contrats d'un client par nom et prenom (insensibles a la casse) | `findByReservation_Client_NomIgnoreCaseAndReservation_Client_PrenomIgnoreCase` | `GET /contrats/client?nom=Ben%20Ali&prenom=Sami` |
| Reservations d'un client et vehicule entre deux dates, date de fin decroissante | `findByClient_IdClientAndVehicule_IdVehiculeAndDateFinBetweenOrderByDateFinDesc` | `GET /reservations/client-vehicule?clientId=1&vehiculeId=1&dateDebut=2026-01-01&dateFin=2026-12-31` |
| Agences ayant au moins un contrat dont le montant depasse le seuil | `findDistinctByVehicules_Reservations_Contrat_MontantTotalGreaterThan` | `GET /agences/contrat-superieur?montant=500` |

## Requetes JPQL

| Besoin | Methode de repository | Endpoint |
|---|---|---|
| Vehicules disponibles par ville, categorie et periode, sans reservation active chevauchante | `findDisponiblesParVilleCategorieEtPeriode` (`IVehiculeRepository`) | `GET /vehicules/disponibles?ville=Tunis&categorie=CITADINE&dateDebut=2026-12-15&dateFin=2026-12-20` |
| Chiffre d'affaires des agences ayant des contrats | `chiffreAffairesParAgence` (`IContratRepository`) | `GET /agences/chiffre-affaires` |
| Contrats valides arrivant a echeance sous N heures | `findValidesArrivantAEcheance` (`IContratRepository`) | `GET /contrats/echeance?heures=48` |
| Top 5 des clients par nombre de reservations | `topClientsParNombreReservations` (`IReservationRepository`) | `GET /reservations/top-clients` |

Une reservation annulee ne bloque pas la disponibilite. Les periodes doivent etre au format ISO `yyyy-MM-dd`; une periode invalide retourne HTTP 400. La categorie doit correspondre a une valeur de `CategorieVehicule` (`CITADINE`, `BERLINE`, `SUV` ou `UTILITAIRE`).

Les reservations ne stockent que des dates (`LocalDate`), sans heure. L'echeance est donc interpretee comme la fin de la date de fin (heure locale); les contrats retournes ont une date de fin dont la fin de journee tombe dans les N prochaines heures. Une precision horaire reelle necessiterait une migration des dates de reservation vers un type date-heure.

## Test dans Postman ou Swagger

1. Demarrer l'API avec une base MySQL disponible.
2. Importer la collection `docs/postman/requetes-metier.postman_collection.json` et l'environnement `docs/postman/local.postman_environment.json`.
3. Choisir l'environnement `local`, puis executer les sept requetes. Adapter les identifiants, dates et noms aux donnees en base.
4. Les memes endpoints peuvent etre executes dans Swagger UI via `Try it out`.

Les resultats dependants des donnees ne peuvent pas etre captures ni certifies sans une base locale peuplee; les requetes de la collection fournissent les appels de test reproductibles.

## Journalisation AOP des services

L'aspect `ServiceLoggingAspect` applique les conseils `@Before`, `@Around`, `@AfterReturning`, `@AfterThrowing` et `@After` aux methodes publiques des classes `*ServiceImpl` dans `tn.esprit.autoloc.service.impl`. Les journaux indiquent la methode, le type de retour ou d'exception et la duree; ils n'affichent pas les valeurs des arguments ni le contenu des reponses.

Les classes source ajoutees sont [AopConfiguration.java](../autoloc-api/src/main/java/tn/esprit/autoloc/config/AopConfiguration.java) et [ServiceLoggingAspect.java](../autoloc-api/src/main/java/tn/esprit/autoloc/config/ServiceLoggingAspect.java). `AopConfiguration` active le proxy AspectJ. Pour verifier les journaux, demarrer l'application et appeler par exemple `GET /api/clients`; les messages `Debut`, `Succes`, `Duree` et `Fin` apparaissent dans la sortie de l'application. La dependance `spring-boot-starter-aspectj` est declaree dans `autoloc-api/pom.xml`.
