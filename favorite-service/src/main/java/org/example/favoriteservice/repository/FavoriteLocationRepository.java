package org.example.favoriteservice.repository;

import org.example.favoriteservice.entity.FavoriteLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FavoriteLocationRepository extends JpaRepository<FavoriteLocation, Long> {
    // проверка на то существует ли эта локация в избранном у пользователя
    boolean existsByUserIdAndLocation_LocationId(Long userId, Long locationId);
    FavoriteLocation findByUserIdAndLocation_LocationId(Long userId, Long locationId);

    List<FavoriteLocation> findAllByUserId(Long userId);
}
