package com.nongkrongfinder.repository;

import com.nongkrongfinder.entity.Favorit;
import com.nongkrongfinder.entity.Tempat;
import com.nongkrongfinder.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FavoritRepository extends JpaRepository<Favorit, Long> {

    List<Favorit> findByUser(User user);

    Optional<Favorit> findByUserAndTempat(User user, Tempat tempat);

    boolean existsByUserAndTempat(User user, Tempat tempat);
}