package ma.argancoop.modules.commandes.domain.usecases;

public interface AnnulerCommandeUseCase {
    record Input(String commandeNumero, String motif, String annulePar) {}
    void execute(Input input);
}
