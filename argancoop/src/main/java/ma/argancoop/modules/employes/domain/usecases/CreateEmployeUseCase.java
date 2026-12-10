package ma.argancoop.modules.employes.domain.usecases;

import ma.argancoop.modules.employes.domain.entities.Employe;

/**
 * Use case interface for creating an employee.
 */
public interface CreateEmployeUseCase {
    Employe execute(Employe employe);
}
