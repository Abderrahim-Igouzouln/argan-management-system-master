package ma.argancoop.modules.employes.domain.usecases;

import ma.argancoop.modules.employes.domain.entities.FichePaie;

import java.util.UUID;

public interface GenererFichePaieUseCase {
    FichePaie execute(UUID employeId);
}
