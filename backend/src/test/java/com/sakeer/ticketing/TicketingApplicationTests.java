package com.sakeer.ticketing;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/** Needs local Postgres with the ticketing_test database (scripts/setup-local-db.sql). */
@SpringBootTest
@ActiveProfiles("test")
class TicketingApplicationTests {

	@Test
	void contextLoads() {
	}

}
