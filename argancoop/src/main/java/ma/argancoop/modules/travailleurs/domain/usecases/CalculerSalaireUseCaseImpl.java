package ma.argancoop.modules.travailleurs.domain.usecases;

import lombok.RequiredArgsConstructor;
import ma.argancoop.modules.travailleurs.domain.entities.Travailleur;
import ma.argancoop.modules.travailleurs.domain.repositories.PresenceRepository;
import ma.argancoop.modules.travailleurs.domain.repositories.TravailleurRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CalculerSalaireUseCaseImpl implements CalculerSalaireUseCase {

    private final PresenceRepository presenceRepository;
    private final TravailleurRepository travailleurRepository;

    @Override
    public Double execute(UUID travailleurId) {
        var travailleurOpt = travailleurRepository.findById(travailleurId);
        if (travailleurOpt.isEmpty()) return 0.0;

        Travailleur travailleur = travailleurOpt.get();
        LocalDate debut = LocalDate.now().withDayOfMonth(1);
        LocalDate fin = LocalDate.now().withDayOfMonth(LocalDate.now().lengthOfMonth());

        var presences = presenceRepository.findByTravailleurIdAndDateBetween(travailleurId, debut, fin);
        long joursPresents = presences.stream().filter(p -> p.isPresent()).count();

        BigDecimal taux = travailleur.getTauxJournalier();
        if (taux == null) return 0.0;

        return taux.multiply(BigDecimal.valueOf(joursPresents)).doubleValue();
    }
}
