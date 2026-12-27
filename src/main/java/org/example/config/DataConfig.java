package org.example.config;

import org.example.service.StockService;
import org.example.service.UserService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@Profile({"stock-1", "stock-2"})
public class DataConfig {

    @Bean
    public CommandLineRunner initData(UserService userService, StockService stockService,
                                      @Value("${app.initial-stock}") int initialStock,
                                      PasswordEncoder encoder) {
        return args -> {
            userService.createUser("A", encoder.encode("12345"));
            userService.createUser("B", encoder.encode("qwert"));
            stockService.addProduct("Mug", initialStock);
        };
    }
}
