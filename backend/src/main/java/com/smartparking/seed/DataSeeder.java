package com.smartparking.seed;

import com.smartparking.model.ParkingLot;
import com.smartparking.model.User;
import com.smartparking.model.UserRole;
import com.smartparking.repo.ParkingLotRepository;
import com.smartparking.repo.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataSeeder {
  @Bean
  CommandLineRunner seedData(UserRepository userRepo, ParkingLotRepository lotRepo) {
    return args -> {
      userRepo.findByEmail("admin@parking.com").orElseGet(() ->
        userRepo.save(new User("Admin", "admin@parking.com", "admin123", UserRole.ADMIN))
      );

      if (lotRepo.count() == 0) {
        lotRepo.save(new ParkingLot("Skyline Hub", "MG Road", 40, 30, 20, 40));
        lotRepo.save(new ParkingLot("Metro Point", "Indiranagar", 35, 26, 18, 35));
        lotRepo.save(new ParkingLot("Tech Park", "Whitefield", 60, 40, 22, 45));
      }
    };
  }
}
