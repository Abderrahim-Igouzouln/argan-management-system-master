package ma.argancoop.modules.commandes;

import ma.argancoop.modules.commandes.domain.entities.Commande;
import ma.argancoop.modules.commandes.domain.entities.LigneCommande;
import ma.argancoop.modules.commandes.domain.entities.StatutCommande;
import ma.argancoop.modules.commandes.domain.repositories.CommandeRepository;
import ma.argancoop.modules.commandes.domain.services.CommandePricingService;
import ma.argancoop.modules.commandes.domain.usecases.AnnulerCommandeUseCase;
import ma.argancoop.modules.commandes.domain.usecases.AnnulerCommandeUseCaseImpl;
import ma.argancoop.modules.commandes.domain.usecases.DuplicateCommandeUseCase;
import ma.argancoop.modules.commandes.domain.usecases.DuplicateCommandeUseCaseImpl;
import ma.argancoop.shared.events.AppEventBus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CommandeControllerTest {

    private CommandeRepository commandeRepository;
    private DuplicateCommandeUseCaseImpl duplicateUseCase;
    private AnnulerCommandeUseCaseImpl annulerUseCase;
    private CommandePricingService pricingService;

    @BeforeEach
    void setUp() {
        commandeRepository = mock(CommandeRepository.class);
        duplicateUseCase = new DuplicateCommandeUseCaseImpl(commandeRepository, new AppEventBus());
        annulerUseCase = new AnnulerCommandeUseCaseImpl(commandeRepository);
        pricingService = new CommandePricingService();
    }

    @Test
    void dupliquerCommande_shouldCloneWithNewNumberAndEnAttente() {
        UUID srcId = UUID.randomUUID();
        var ligne = LigneCommande.builder()
                .id(UUID.randomUUID())
                .produitId(UUID.randomUUID())
                .nomProduitSnapshot("Huile d'Argan")
                .quantite(2)
                .prixUnitaire(BigDecimal.valueOf(25.00))
                .build();
        var src = Commande.builder()
                .id(srcId)
                .numero("CMD-001")
                .clientId(UUID.randomUUID())
                .lignes(List.of(ligne))
                .statut(StatutCommande.LIVREE)
                .remise(BigDecimal.TEN)
                .fraisLivraison(BigDecimal.valueOf(5.00))
                .build();

        when(commandeRepository.findById(srcId)).thenReturn(Optional.of(src));
        when(commandeRepository.generateNextNumero()).thenReturn("CMD-TEST-DUP-001");
        when(commandeRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var input = new DuplicateCommandeUseCase.Input(srcId, UUID.randomUUID());
        Commande result = duplicateUseCase.execute(input);

        assertNotNull(result);
        assertEquals("CMD-TEST-DUP-001", result.getNumero());
        assertEquals(StatutCommande.EN_ATTENTE, result.getStatut());
        assertEquals(src.getClientId(), result.getClientId());
        assertEquals(src.getRemise(), result.getRemise());
        assertEquals(src.getFraisLivraison(), result.getFraisLivraison());
        assertEquals(1, result.getLignes().size());
        assertEquals("Huile d'Argan", result.getLignes().get(0).getNomProduitSnapshot());
        assertEquals(2, result.getLignes().get(0).getQuantite());
        verify(commandeRepository).save(any());
    }

    @Test
    void dupliquerCommande_whenNotFound_shouldThrow() {
        when(commandeRepository.findById(any())).thenReturn(Optional.empty());
        var input = new DuplicateCommandeUseCase.Input(UUID.randomUUID(), UUID.randomUUID());
        assertThrows(IllegalArgumentException.class, () -> duplicateUseCase.execute(input));
    }

    @Test
    void calculTotalAvecRemise_shouldIncludeDiscountAndShipping() {
        var ligne1 = LigneCommande.builder()
                .id(UUID.randomUUID()).produitId(UUID.randomUUID())
                .nomProduitSnapshot("Produit A").quantite(2).prixUnitaire(BigDecimal.valueOf(25.00))
                .build();
        var ligne2 = LigneCommande.builder()
                .id(UUID.randomUUID()).produitId(UUID.randomUUID())
                .nomProduitSnapshot("Produit B").quantite(3).prixUnitaire(BigDecimal.valueOf(8.00))
                .build();
        var cmd = Commande.builder()
                .lignes(List.of(ligne1, ligne2))
                .remise(BigDecimal.TEN)
                .fraisLivraison(BigDecimal.valueOf(5.00))
                .build();

        assertEquals(BigDecimal.valueOf(74.00).setScale(2), pricingService.calculerSousTotal(cmd));
        assertEquals(BigDecimal.valueOf(7.40).setScale(2), pricingService.calculerRemise(cmd));
        assertEquals(BigDecimal.valueOf(66.60).setScale(2), cmd.getTotalHT());
        assertEquals(BigDecimal.valueOf(13.32).setScale(2), pricingService.calculerTVA(cmd));
        assertEquals(BigDecimal.valueOf(84.92).setScale(2), pricingService.calculerTotalTTC(cmd));
    }

    @Test
    void annulationCommandeLivree_shouldThrow() {
        var commande = Commande.builder()
                .id(UUID.randomUUID()).numero("CMD-LIV")
                .statut(StatutCommande.LIVREE).build();
        when(commandeRepository.findByNumero("CMD-LIV")).thenReturn(Optional.of(commande));
        var input = new AnnulerCommandeUseCase.Input("CMD-LIV", "Test", "user-1");
        assertThrows(IllegalStateException.class, () -> annulerUseCase.execute(input));
        verify(commandeRepository, never()).save(any());
    }

    @Test
    void annulationSansMotif_shouldThrow() {
        var commande = Commande.builder()
                .id(UUID.randomUUID()).numero("CMD-MOTIF")
                .statut(StatutCommande.EN_ATTENTE).build();
        when(commandeRepository.findByNumero("CMD-MOTIF")).thenReturn(Optional.of(commande));
        var input = new AnnulerCommandeUseCase.Input("CMD-MOTIF", "", "user-1");
        var ex = assertThrows(IllegalArgumentException.class, () -> annulerUseCase.execute(input));
        assertTrue(ex.getMessage().contains("motif"));
        verify(commandeRepository, never()).save(any());
    }
}
