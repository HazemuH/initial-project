package com.biomedilab.utility.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.biomedilab.utility.service.EmailService;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = NotificationController.class)
@AutoConfigureMockMvc(addFilters = false)
class NotificationControllerTest {
	@Autowired
	MockMvc mockMvc;

	@MockBean
	EmailService emailService;

	@Test
	void sendEmail_returnsAccepted() throws Exception {
		String body = "{\"to\":\"a@b.com\",\"subject\":\"s\",\"template\":\"t\",\"data\":{}}";
		mockMvc.perform(post("/utility/notify/email").contentType(MediaType.APPLICATION_JSON).content(body))
			.andExpect(status().isAccepted());
	}
} 