package ee.taltech.iti0302_backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.RestController;


@SpringBootApplication
@RestController
public class Iti0302BackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(Iti0302BackendApplication.class, args);
	}

}
