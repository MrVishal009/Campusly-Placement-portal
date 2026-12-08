package com.campusly.portal.repo;
import com.campusly.portal.model.PlacementUser;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface UserRepository extends JpaRepository<PlacementUser,Long>{ Optional<PlacementUser> findByEmailIgnoreCase(String email); boolean existsByEmailIgnoreCase(String email); }
