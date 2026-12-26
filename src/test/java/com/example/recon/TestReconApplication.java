package com.example.recon;

import org.springframework.boot.SpringApplication;

public class TestReconApplication {

	public static void main(String[] args) {
		SpringApplication.from(ReconApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
