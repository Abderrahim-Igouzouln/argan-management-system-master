package ma.argancoop.modules.employes.data.models;

import ma.argancoop.modules.employes.domain.entities.Poste;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record EmployeDTO(
    UUID id,
    String nom,
    String prenom,
    String cin,
    String telephone,
    String email,
    Poste poste,
    BigDecimal salaireMensuel,
    LocalDate dateEmbauche,
    String cnss,
    String departement,
    boolean actif
) {}
