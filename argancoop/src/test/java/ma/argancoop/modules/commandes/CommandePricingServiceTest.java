package ma.argancoop.modules.commandes;

import ma.argancoop.modules.commandes.domain.entities.Commande;
import ma.argancoop.modules.commandes.domain.entities.LigneCommande;
import ma.argancoop.modules.commandes.domain.services.CommandePricingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class CommandePricingServiceTest {

    private CommandePricingService service;

    @BeforeEach
    void setUp() {
        service = new CommandePricingService();
    }

    private LigneCommande ligne(double prix, int qte) {
        return LigneCommande.builder()
                .id(UUID.randomUUID())
                .produitId(UUID.randomUUID())
                .nomProduitSnapshot("Produit")
                .quantite(qte)
                .prixUnitaire(BigDecimal.valueOf(prix))
                .build();
    }

    @Test
    void calculerSousTotal_shouldSumAllLignes() {
        var cmd = Commande.builder()
                .lignes(List.of(ligne(25, 2), ligne(8, 3)))
                .remise(BigDecimal.TEN)
                .fraisLivraison(BigDecimal.valueOf(5))
                .build();
        assertEquals(BigDecimal.valueOf(74.00).setScale(2), service.calculerSousTotal(cmd));
    }

    @Test
    void calculerRemise_shouldReturn10PercentOfSousTotal() {
        var cmd = Commande.builder()
                .lignes(List.of(ligne(25, 2), ligne(8, 3)))
                .remise(BigDecimal.TEN)
                .build();
        assertEquals(BigDecimal.valueOf(7.40).setScale(2), service.calculerRemise(cmd));
    }

    @Test
    void calculerTVA_shouldReturn20PercentOfTotalHT() {
        var cmd = Commande.builder()
                .lignes(List.of(ligne(100, 1)))
                .remise(BigDecimal.ZERO)
                .build();
        assertEquals(BigDecimal.valueOf(20.00).setScale(2), service.calculerTVA(cmd));
    }

    @Test
    void calculerTotalTTC_shouldIncludeFraisLivraison() {
        var cmd = Commande.builder()
                .lignes(List.of(ligne(100, 1)))
                .remise(BigDecimal.ZERO)
                .fraisLivraison(BigDecimal.valueOf(10))
                .build();
        assertEquals(BigDecimal.valueOf(130.00).setScale(2), service.calculerTotalTTC(cmd));
    }

    @Test
    void calculerTotalTTC_whenNoFraisLivraison_shouldUseZero() {
        var cmd = Commande.builder()
                .lignes(List.of(ligne(100, 1)))
                .remise(BigDecimal.ZERO)
                .build();
        assertEquals(BigDecimal.valueOf(120.00).setScale(2), service.calculerTotalTTC(cmd));
    }

    @Test
    void pricing_withRealCommande_shouldCalculateCorrectly() {
        var ligne1 = LigneCommande.builder()
                .id(UUID.randomUUID())
                .produitId(UUID.randomUUID())
                .nomProduitSnapshot("Huile d'Argan 250ml")
                .quantite(2)
                .prixUnitaire(BigDecimal.valueOf(25.00))
                .build();
        var ligne2 = LigneCommande.builder()
                .id(UUID.randomUUID())
                .produitId(UUID.randomUUID())
                .nomProduitSnapshot("Savon au miel")
                .quantite(3)
                .prixUnitaire(BigDecimal.valueOf(8.00))
                .build();
        var commande = Commande.builder()
                .id(UUID.randomUUID())
                .lignes(List.of(ligne1, ligne2))
                .remise(BigDecimal.TEN)
                .fraisLivraison(BigDecimal.valueOf(5.00))
                .build();
        assertEquals(BigDecimal.valueOf(74.00).setScale(2), service.calculerSousTotal(commande));
        assertEquals(BigDecimal.valueOf(7.40).setScale(2), service.calculerRemise(commande));
        assertEquals(BigDecimal.valueOf(13.32).setScale(2), service.calculerTVA(commande));
        assertEquals(BigDecimal.valueOf(84.92).setScale(2), service.calculerTotalTTC(commande));
    }
}
