package ma.argancoop.modules.auth.domain.usecases;

public interface UseCaseWithPassword<I, O> {
    O execute(I input);
}
