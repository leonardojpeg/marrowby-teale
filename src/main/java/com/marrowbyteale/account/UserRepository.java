package com.marrowbyteale.account;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {

    /** Expects an email already normalised with {@link User#normaliseEmail(String)}. */
    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByUsernameKey(String usernameKey);

    Optional<User> findByUsernameKey(String usernameKey);
}
