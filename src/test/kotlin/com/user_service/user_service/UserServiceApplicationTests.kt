package com.user_service.user_service

import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest

@SpringBootTest(properties = ["jwt.secret=test-only-secret-at-least-32-bytes-long"])
class UserServiceApplicationTests {

	@Test
	fun contextLoads() {
	}

}
