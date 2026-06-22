package com.hulkhiretech.payments.util;

import com.hulkhiretech.payments.paypal.ErrorDetail;
import com.hulkhiretech.payments.paypal.PaypalErrorResponse;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ErrorUtil {
	
	public static String generateErrorMessage(PaypalErrorResponse response) {
		log.info("Generating error message from PayPal response: {}", response);

	    if (response == null) {
	    	log.warn("Received null PayPal error response");
	        return "";
	    }

	    StringBuilder sb = new StringBuilder();

	    // helper to append safely
	    java.util.function.Consumer<String> appendIfNotNull = value -> {
	        if (value != null && !value.trim().isEmpty()) {
	            if (sb.length() > 0) {
	                sb.append(" | ");
	            }
	            sb.append(value);
	        }
	    };

	    appendIfNotNull.accept(response.getName());
	    appendIfNotNull.accept(response.getMessage());
	    appendIfNotNull.accept(response.getError());
	    appendIfNotNull.accept(response.getErrorDescription());

	    if (response.getDetails() != null && !response.getDetails().isEmpty()) {
	        ErrorDetail detail = response.getDetails().get(0);

	        if (detail != null) {
	            appendIfNotNull.accept(detail.getField());
	            appendIfNotNull.accept(detail.getIssue());
	            appendIfNotNull.accept(detail.getDescription());
	        }
	    }

	    log.info("Generated error message: {}", sb.toString());
	    return sb.toString();
	}

}
