package ma.argancoop.modules.commandes;

import ma.argancoop.modules.commandes.domain.entities.Commande;
import ma.argancoop.modules.commandes.domain.entities.StatutCommande;
import ma.argancoop.modules.commandes.domain.repositories.CommandeRepository;
import ma.argancoop.modules.commandes.domain.usecases.AnnulerCommandeUseCase;
import ma.argancoop.modules.commandes.domain.usecases.AnnulerCommandeUseCaseImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AnnulerCommandeUseCaseTest {

    private CommandeRepository commandeRepository;
    private AnnulerCommandeUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        commandeRepository = mock(CommandeRepository.class);
        useCase = new AnnulerCommandeUseCaseImpl(commandeRepository);
    }

    @Test
    void execute_whenCommandeNotFound_shouldThrowIllegalArgumentException() {
        when(commandeRepository.findByNumero("CMD-001")).thenReturn(Optional.empty());
        var input = new AnnulerCommandeUseCase.Input("CMD-001", "Demande client", "user-1");
        var ex = assertThrows(IllegalArgumentException.class, () -> useCase.execute(input));
        assertTrue(ex.getMessage().contains("CMD-001"));
        verify(commandeRepository, never()).save(any());
    }

    @Test
    void execute_whenCommandeIsAnnulable_shouldCancelAndSave() {
        var commande = Commande.builder()
                .id(UUID.randomUUID())
                .numero("CMD-001")
                .statut(StatutCommande.EN_ATTENTE)
                .build();
        when(commandeRepository.findByNumero("CMD-001")).thenReturn(Optional.of(commande));
        var input = new AnnulerCommandeUseCase.Input("CMD-001", "Demande client", "user-1");
        useCase.execute(input);

        assertEquals(StatutCommande.ANNULEE, commande.getStatut());
        assertEquals("Demande client", commande.getMotifAnnulation());
        verify(commandeRepository).save(commande);
    }

    @Test
    void execute_whenCommandeIsNotAnnulable_shouldThrowIllegalStateException() {
        var commande = Commande.builder()
                .id(UUID.randomUUID())
                .numero("CMD-002")
                .statut(StatutCommande.LIVREE)
                .build();
        when(commandeRepository.findByNumero("CMD-002")).thenReturn(Optional.of(commande));
        var input2 = new AnnulerCommandeUseCase.Input("CMD-002", "Rupture stock", "user-2");
        var ex = assertThrows(IllegalStateException.class, () -> useCase.execute(input2));
        assertTrue(ex.getMessage().contains("LIVREE"));
        verify(commandeRepository, never()).save(any());
    }

    @Test
    void execute_withRealCommandeEnAttente_shouldCancelSuccessfully() {
        var commande = Commande.builder()
                .id(UUID.randomUUID())
                .numero("CMD-003")
                .statut(StatutCommande.EN_ATTENTE)
                .build();
        when(commandeRepository.findByNumero("CMD-003")).thenReturn(Optional.of(commande));
        var input = new AnnulerCommandeUseCase.Input("CMD-003", "Rupture stock", "user-2");
        useCase.execute(input);

        assertEquals(StatutCommande.ANNULEE, commande.getStatut());
        assertEquals("Rupture stock", commande.getMotifAnnulation());
        verify(commandeRepository).save(commande);
    }
}
