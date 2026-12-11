package com.quejapp.quejapi;

import com.quejapp.quejapi.repository.ComplaintRepository;
import com.quejapp.quejapi.repository.PasswordResetTokenRepository;
import com.quejapp.quejapi.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest
@ActiveProfiles("test")
class QuejapiApplicationTests {

	@MockitoBean
	private MongoTemplate mongoTemplate;

	@MockitoBean
	private UserRepository userRepository;

	@MockitoBean
	private ComplaintRepository complaintRepository;

	@MockitoBean
	private PasswordResetTokenRepository passwordResetTokenRepository;

	@Test
	void contextLoads() {
	}
}