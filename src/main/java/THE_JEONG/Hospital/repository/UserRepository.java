package THE_JEONG.Hospital.repository;

import THE_JEONG.Hospital.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Integer> {

    Optional<User> findByEmail(String email);

    Optional<User> findByUserId(Integer userId);

    boolean existsByEmail(String email);
}
