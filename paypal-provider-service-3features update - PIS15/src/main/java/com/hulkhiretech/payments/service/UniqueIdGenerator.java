package com.hulkhiretech.payments.service;

import java.util.UUID;

import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class UniqueIdGenerator {
	
	public String getUniqueReqId() {
		return UUID.randomUUID().toString();
	}

}
