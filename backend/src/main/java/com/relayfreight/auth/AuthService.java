package com.relayfreight.auth;
import com.relayfreight.core.Utils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.Map;

@Service
public class AuthService {
    @Autowired UserRepository userRepo;
    @Autowired DriverRepository driverRepo;
    @Autowired NotificationPreferenceRepository prefRepo;
    @Autowired Utils utils;

    public Map<String, Object> register(Map<String, String> req) {
        if (userRepo.existsByEmail(req.get("email"))) throw new RuntimeException("Email already registered");
        User user = new User();
        user.setName(req.get("name")); user.setEmail(req.get("email")); user.setPassword(req.get("password"));
        user.setRole(req.getOrDefault("role", "SHIPPER").toUpperCase());
        user = userRepo.save(user);
        if ("DRIVER".equals(user.getRole())) {
            Driver driver = new Driver();
            driver.setUserId(user.getId()); driver.setCity(req.getOrDefault("city", "Delhi"));
            driver.setTruckNumber(req.getOrDefault("truckNumber", "TRK001"));
            driver.setTruckType(req.getOrDefault("truckType", "General"));
            driver.setPhone(req.getOrDefault("phone", ""));
            driverRepo.save(driver);
        }
        NotificationPreference pref = new NotificationPreference(); pref.setUserId(user.getId()); prefRepo.save(pref);
        String token = utils.generateToken(user.getEmail(), user.getRole(), user.getId());
        return Map.of("token", token, "id", user.getId(), "name", user.getName(), "email", user.getEmail(), "role", user.getRole());
    }

    public Map<String, Object> login(Map<String, String> req) {
        User user = userRepo.findByEmail(req.get("email")).orElseThrow(() -> new RuntimeException("User not found"));
        if (!user.getPassword().equals(req.get("password"))) throw new RuntimeException("Invalid password");
        String token = utils.generateToken(user.getEmail(), user.getRole(), user.getId());
        return Map.of("token", token, "id", user.getId(), "name", user.getName(), "email", user.getEmail(), "role", user.getRole());
    }

    public User me(Long userId) { return userRepo.findById(userId).orElseThrow(); }

    public User updateProfile(Long userId, Map<String, String> req) {
        User user = userRepo.findById(userId).orElseThrow();
        if (req.containsKey("name")) user.setName(req.get("name"));
        if (req.containsKey("phone")) user.setPhone(req.get("phone"));
        if (req.containsKey("profilePhoto")) user.setProfilePhoto(req.get("profilePhoto"));
        user.setUpdatedAt(LocalDateTime.now());
        user = userRepo.save(user);
        if ("DRIVER".equals(user.getRole())) {
            Driver driver = driverRepo.findByUserId(userId).orElse(new Driver());
            driver.setUserId(userId);
            if (req.containsKey("city")) driver.setCity(req.get("city"));
            if (req.containsKey("truckNumber")) driver.setTruckNumber(req.get("truckNumber"));
            if (req.containsKey("truckType")) driver.setTruckType(req.get("truckType"));
            driverRepo.save(driver);
        }
        return user;
    }

    public void changePassword(Long userId, Map<String, String> req) {
        User user = userRepo.findById(userId).orElseThrow();
        if (!user.getPassword().equals(req.get("currentPassword"))) throw new RuntimeException("Current password is incorrect");
        user.setPassword(req.get("newPassword")); userRepo.save(user);
    }

    public Driver getDriverByUserId(Long userId) { return driverRepo.findByUserId(userId).orElse(null); }
}
