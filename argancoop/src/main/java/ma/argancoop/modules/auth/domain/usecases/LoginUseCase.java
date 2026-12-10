package ma.argancoop.modules.auth.domain.usecases;

public interface LoginUseCase extends UseCaseWithPassword<LoginUseCase.Input, LoginUseCase.Output> {
    record Input(String username, char[] password) {}
    record Output(ma.argancoop.modules.auth.domain.entities.User user, String token) {}
}
