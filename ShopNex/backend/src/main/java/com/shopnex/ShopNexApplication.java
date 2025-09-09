package com.shopnex;

import com.shopnex.model.User;
import com.shopnex.model.UserRole; // Add this import
import com.shopnex.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class ShopNexApplication {
	public static void main(String[] args) {
		SpringApplication.run(ShopNexApplication.class, args);
	}

	@Bean
	public CommandLineRunner createAdminUser(@Autowired UserRepository userRepository,
											 @Autowired PasswordEncoder passwordEncoder) {
		return args -> {
			// Check if admin user already exists
			if (userRepository.findByEmail("admin@shopnex.com").isEmpty()) {
				User adminUser = new User();
				adminUser.setEmail("admin@shopnex.com");
				adminUser.setPassword(passwordEncoder.encode("admin123"));
				adminUser.setName("Admin User");
				adminUser.setFirstName("Admin");  // Add this line
				adminUser.setLastName("User");    // Add this line
				adminUser.setRole(UserRole.ADMIN);
				adminUser.setAvatar("default-avatar.jpg");

				userRepository.save(adminUser);
				System.out.println("Admin user created successfully!");
			}
		};
	}
}