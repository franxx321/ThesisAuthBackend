package backend.auth.services.interfaces;

import backend.auth.domain.User;

import java.util.Optional;

public interface UserService {

    Optional<User> findByEmail(String email);

    User findById(Long id);
}
