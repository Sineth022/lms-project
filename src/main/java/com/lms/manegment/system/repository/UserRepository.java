package com.lms.manegment.system.repository;

import com.lms.manegment.system.entity.User;
import com.lms.manegment.system.entity.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    boolean existsByPhone(String phone);
    Optional<User> findByPasswordResetToken(String token);
    Optional<User> findByEmailChangeToken(String token);
    List<User> findByRole(Role role);
}
