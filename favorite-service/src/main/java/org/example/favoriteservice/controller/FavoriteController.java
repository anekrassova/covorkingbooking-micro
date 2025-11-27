package org.example.favoriteservice.controller;

import org.example.favoriteservice.service.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/favorite")
public class FavoriteController {
    @Autowired
    private FavoriteService favoriteLocationService;

    @PostMapping("/add")
    public ResponseEntity<String> addToFavorites(@RequestHeader("Authorization") String token, @RequestBody Map<String, String> request) {
        try {
            Long locationId = Long.parseLong(request.get("locationId"));
            favoriteLocationService.addToFavorites(token, locationId);
            return ResponseEntity.ok("Локация добавлена в избранное");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/remove")
    public ResponseEntity<String> removeFromFavorites(@RequestHeader("Authorization") String token, @RequestParam Long locationId) {
        try {
            favoriteLocationService.removeFromFavorites(token, locationId);
            return ResponseEntity.ok("Локация удалена из избранного");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/my")
    public ResponseEntity<?> getMyFavorites(@RequestHeader("Authorization") String token) {
        try {
            return ResponseEntity.ok(favoriteLocationService.getUserFavorites(token));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
