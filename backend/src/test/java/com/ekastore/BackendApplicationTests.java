package com.ekastore;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable(named = "EKA_INTEGRATION_TEST", matches = "true")
@SpringBootTest
class BackendApplicationTests {

	@Test
	void contextLoads() {
	}

}
