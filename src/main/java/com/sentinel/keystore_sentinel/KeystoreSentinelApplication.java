package com.sentinel.keystore_sentinel;

import com.sentinel.keystore_sentinel.config.SapIntegrationProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(SapIntegrationProperties.class)
public class KeystoreSentinelApplication {

	public static void main(String[] args) {
		SpringApplication.run(KeystoreSentinelApplication.class, args);
	}
}