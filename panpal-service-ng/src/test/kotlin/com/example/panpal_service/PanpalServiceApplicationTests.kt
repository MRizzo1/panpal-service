package com.example.panpal_service

import com.panpal.service.PanpalServiceApplication
import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles

@SpringBootTest(classes = [PanpalServiceApplication::class])
@ActiveProfiles("test")
class PanpalServiceApplicationTests {

	@Test
	fun contextLoads() {
	}

}
