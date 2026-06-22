package com.hulkhiretech.payments.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hulkhiretech.payments.constant.Constant;
import com.hulkhiretech.payments.http.HttpRequest;
import com.hulkhiretech.payments.http.HttpServiceEngine;
import com.hulkhiretech.payments.paypal.PaypalAuthResponse;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class TokenService {

	@Value("${paypal.clientId}")
	private String clientId;

	@Value("${paypal.clientSecret}")
	private String clientSecret;

	@Value("${paypal.oauthUrl}")
	private String paypalOAuthUrl;

	private final HttpServiceEngine httpServiceEngine;

	private final ObjectMapper objectMapper;
	
	// TODO we need to replace this with a proper redis cache solution.
	private static String accessToken;   

	public String getAccessToken() {
		if (accessToken != null) {
			log.info("Using cached access token");
			return accessToken;
		}
		
		log.info("Generating access token...");

		HttpHeaders ourCustomHeaders = new HttpHeaders();// Our header class
		ourCustomHeaders.setBasicAuth(clientId, clientSecret);
		ourCustomHeaders.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

		MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
		body.add(Constant.GRANT_TYPE, Constant.CLIENT_CREDENTIALS);

		HttpRequest httpRequest = HttpRequest.builder()   
				.httpMethod(HttpMethod.POST)
				.url(paypalOAuthUrl)
				.httpHeaders(ourCustomHeaders)
				.body(body)
				.build();

		ResponseEntity<String> paypalOAuthResponseJson = httpServiceEngine.makeHttpCall(httpRequest);
		log.info("HttpServiceEngine response={}", paypalOAuthResponseJson);

		try {
			PaypalAuthResponse response =
					objectMapper.readValue(
							paypalOAuthResponseJson.getBody(), 
							PaypalAuthResponse.class);
			
			accessToken = response.getAccessToken();
			log.info("Parsed access token: {}", accessToken);
			return accessToken;
			
		} catch (Exception e) {
			log.error("Error parsing PayPal OAuth response", e);
			throw new RuntimeException("Failed to parse PayPal OAuth response", e);
		}

	}
}
