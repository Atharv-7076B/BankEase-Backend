package com.bankease;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.bankease.Domain.AccType;
import com.bankease.Domain.Role;
import com.bankease.Model.AccountTypeConfig;
import com.bankease.Model.User;
import com.bankease.Repository.AccountTypeConfigRepository;
import com.bankease.Repository.UserRepository;

@SpringBootApplication
@Configuration
public class BankEaseApplication {



	public static void main(String[] args) {
		SpringApplication.run(BankEaseApplication.class, args);
	}
//

	@Bean
	CommandLineRunner createAdmin(UserRepository userRepository, PasswordEncoder passwordEncoder) {
		return args -> {

			if (userRepository.findByEmail("notam4040@gmail.com").isEmpty()) {
				User admin = new User();
				admin.setName("Atharv Mohite");
				admin.setEmail("notam4040@gmail.com");
				admin.setPassword(passwordEncoder.encode("Atharv7076"));
				admin.setRole(Role.ADMIN);

				userRepository.save(admin);

				System.out.println("Admin user created");
			}
		};
	}

	@Bean
	CommandLineRunner setDefaultConfig(AccountTypeConfigRepository repo) {
		return args -> {

			// SAVING ACCOUNT CONFIG
			if(repo.findById(AccType.SAVING_ACCOUNT).isEmpty()) {

				AccountTypeConfig saving = new AccountTypeConfig();
				saving.setAccType(AccType.SAVING_ACCOUNT);
				saving.setMinBalance(1000.0);
				saving.setWithDrawLimit(20000.0);
				repo.save(saving);
			}

			// CURRENT ACCOUNT CONFIG
			if(repo.findById(AccType.CURRENT_ACCOUNT).isEmpty()) {

				AccountTypeConfig current = new AccountTypeConfig();
				current.setAccType(AccType.CURRENT_ACCOUNT);
				current.setMinBalance(0.0);
				current.setWithDrawLimit(500000.0); // no limit

				repo.save(current);
			}

			System.out.println("Default Account Configurations Loaded");
		};
	}
}

