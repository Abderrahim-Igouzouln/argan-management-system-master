package ma.argancoop.modules.employes.domain.usecases;

import lombok.RequiredArgsConstructor;
import ma.argancoop.modules.employes.domain.entities.Employe;
import ma.argancoop.modules.employes.domain.entities.FichePaie;
import ma.argancoop.modules.employes.domain.repositories.EmployeRepository;
import ma.argancoop.modules.employes.domain.repositories.FichePaieRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GenererFichePaieUseCaseImpl implements GenererFichePaieUseCase {

    private final FichePaieRepository fichePaieRepository;
    private final EmployeRepository employeRepository;

    @Override
    public FichePaie execute(UUID employeId) {
        var employeOpt = employeRepository.findById(employeId);
        if (employeOpt.isEmpty()) return null;

        Employe employe = employeOpt.get();
        LocalDate now = LocalDate.now();

        FichePaie fiche = FichePaie.builder()
                .employeId(employeId)
                .mois(now.getMonthValue())
                .annee(now.getYear())
                .salaireBase(employe.getSalaireMensuel() != null ? employe.getSalaireMensuel() : BigDecimal.ZERO)
                .primes(BigDecimal.ZERO)
                .deductions(BigDecimal.ZERO)
                .build();

        BigDecimal salaireNet = fiche.getSalaireNet();
        fiche = FichePaie.builder()
                .employeId(employeId)
                .mois(now.getMonthValue())
                .annee(now.getYear())
                .salaireBase(employe.getSalaireMensuel() != null ? employe.getSalaireMensuel() : BigDecimal.ZERO)
                .primes(BigDecimal.ZERO)
                .deductions(BigDecimal.ZERO)
                .salaireNet(salaireNet)
                .pdfGenerer(false)
                .build();

        return fichePaieRepository.save(fiche);
    }
}
