package com.hulkhiretech.payments.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hulkhiretech.payments.pojo.MyRequest;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/test")
@Slf4j
@RequiredArgsConstructor
public class TestController {
	
	private final ObjectMapper objectMapper;
	
	@GetMapping
	public String myMethod() {
		log.info("This is a log message from myMethod.");
		
		return "Hello, World! - from myMethod()";
	}
	
	@GetMapping("/m2")
	public String myMethod2() {
		log.info("This is a log message from myMethod2.");
		
		return "Hello, World! - from myMethod2()";
	}
	
	@PostMapping("/{pathVar1}")
	//@ResponseStatus(HttpStatus.CREATED)
	public ResponseEntity<MyRequest> myMethodPost(
			@RequestParam("key1") String key1, 
			@RequestParam String key2, 
			@RequestParam String key3,
			@PathVariable String pathVar1,
			@RequestHeader("my-header-key") String myHeaderValue,
			@RequestBody MyRequest requestBodyAsObj) {
		
		log.info("This is a log message from myMethodPost.");
		log.info("Received parameters: key1={}, key2={}, key3={}", key1, key2, key3);
		log.info("Received path variable: pathVar1={}", pathVar1);
		log.info("Received header: myHeaderValue={}", myHeaderValue);
		log.info("Received request body: {}", requestBodyAsObj);
		
		
		String returnString = "Hello, World! - from myMethodPost()"
				+ "\nQuery parameters: key1=" + key1 + ", key2=" + key2 + ", key3=" + key3
				+ "\nPathVariable pathVar1=" + pathVar1
				+ "\nHeader myHeaderValue=" + myHeaderValue
				+ "\nRequest body requestBodyAsObj: " + requestBodyAsObj;
		
		return ResponseEntity
		        .status(HttpStatus.CREATED)
		        .header("X-Custom-Header", "my-value")
		        .body(requestBodyAsObj);
	}
	
	@PostMapping("/m2")
	public String myMethodPost2() {
		log.info("This is a log message from myMethodPost2.");
		
		return "Hello, World! - from myMethodPost2()";
	}
	
	private MyRequest getObjectFromRequestBody(String requestBody) {
		try {
			MyRequest obj = objectMapper.readValue(requestBody, MyRequest.class);
			return obj;
		} catch (Exception e) {
			throw new RuntimeException("Error parsing request body", e);
		}
	}

}
