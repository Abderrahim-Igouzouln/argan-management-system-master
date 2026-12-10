package ma.argancoop.modules.employes.domain.usecases;

import ma.argancoop.modules.employes.domain.entities.Employe;
import ma.argancoop.modules.employes.domain.repositories.EmployeRepository;
import org.springframework.stereotype.Service;

/**
 * Implementation of CreateEmployeUseCase.
 */
@Service
public class CreateEmployeUseCaseImpl implements CreateEmployeUseCase {

    private final EmployeRepository employeRepository;

    public CreateEmployeUseCaseImpl(EmployeRepository employeRepository) {
        this.employeRepository = employeRepository;
    }

    @Override
    public Employe execute(Employe employe) {
        return employeRepository.save(employe);
    }
}
