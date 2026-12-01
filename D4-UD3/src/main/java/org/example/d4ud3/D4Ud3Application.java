package org.example.d4ud3;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.security.autoconfigure.UserDetailsServiceAutoConfiguration;

@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class D4Ud3Application {

    public static void main(String[] args) {
        SpringApplication.run(D4Ud3Application.class, args);
    }

}
