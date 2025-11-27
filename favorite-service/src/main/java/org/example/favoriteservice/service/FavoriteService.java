package org.example.favoriteservice.service;

import org.example.favoriteservice.entity.FavoriteLocation;
import org.example.favoriteservice.entity.Location;
import org.example.favoriteservice.feign.UserClient;
import org.example.favoriteservice.repository.FavoriteLocationRepository;
import org.example.favoriteservice.repository.LocationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FavoriteService {
    @Autowired
    private FavoriteLocationRepository favoriteLocationRepository;

    @Autowired
    private LocationRepository locationRepository;

    @Autowired
    private UserClient userClient;

    private Long getUserIdFromToken(String token) {
        return userClient.getUserIdFromToken(token);
    }

    public void addToFavorites(String token, Long locationId) {
        Long userId = getUserIdFromToken(token);

        Location location = locationRepository.findById(locationId)
                .orElseThrow(() -> new RuntimeException("Локация не найдена"));

        if (favoriteLocationRepository.existsByUserIdAndLocation_LocationId(userId, locationId)) {
            throw new RuntimeException("Эта локация уже в вашем избранном");
        }

        FavoriteLocation favoriteLocation = new FavoriteLocation();
        favoriteLocation.setUserId(userId);
        favoriteLocation.setLocation(location);

        favoriteLocationRepository.save(favoriteLocation);
    }

    public void removeFromFavorites(String token, Long locationId) {
        Long userId = getUserIdFromToken(token);

        Location location = locationRepository.findById(locationId)
                .orElseThrow(() -> new RuntimeException("Локация не найдена"));

        if (!favoriteLocationRepository.existsByUserIdAndLocation_LocationId(userId, locationId)) {
            throw new RuntimeException("Эта локация не найдена в вашем избранном");
        }

        FavoriteLocation favoriteLocation = favoriteLocationRepository
                .findByUserIdAndLocation_LocationId(userId, locationId);

        if (favoriteLocation == null) {
            throw new RuntimeException("Ошибка при получении записи");
        }

        favoriteLocationRepository.delete(favoriteLocation);
    }

    public List<Location> getUserFavorites(String token) {
        Long userId = getUserIdFromToken(token);

        List<FavoriteLocation> favorites = favoriteLocationRepository.findAllByUserId(userId);
        return favorites.stream()
                .map(FavoriteLocation::getLocation)
                .toList();
    }
}
