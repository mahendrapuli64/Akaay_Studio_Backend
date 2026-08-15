package com.studio.ASP;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class AspApplication {
	
	public static void main(String[] args) {
		SpringApplication app = new SpringApplication(AspApplication.class);
		app.addListeners(new com.studio.ASP.configuration.OnLoadData());
        app.run(args);
      
	}

}
