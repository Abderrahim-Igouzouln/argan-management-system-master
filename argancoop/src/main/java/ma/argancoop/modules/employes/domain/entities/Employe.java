package ma.argancoop.modules.employes.domain.entities;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class Employe {
    private final UUID id;
    private String nom;
    private String prenom;
    private String cin;
    private String telephone;
    private String email;
    private Poste poste;
    private BigDecimal salaireMensuel;
    private LocalDate dateEmbauche;
    private String cnss;
    private String departement;
    private boolean actif;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
