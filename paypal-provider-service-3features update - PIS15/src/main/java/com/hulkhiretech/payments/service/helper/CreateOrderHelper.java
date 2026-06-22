package com.hulkhiretech.payments.service.helper;

import java.util.Collections;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.hulkhiretech.payments.constant.Constant;
import com.hulkhiretech.payments.constant.ErrorCodeEnum;
import com.hulkhiretech.payments.exception.PaypalProviderException;
import com.hulkhiretech.payments.http.HttpRequest;
import com.hulkhiretech.payments.paypal.PaypalErrorResponse;
import com.hulkhiretech.payments.paypal.createorder.req.Amount;
import com.hulkhiretech.payments.paypal.createorder.req.CreateOrderRequest;
import com.hulkhiretech.payments.paypal.createorder.req.ExperienceContext;
import com.hulkhiretech.payments.paypal.createorder.req.PaymentSource;
import com.hulkhiretech.payments.paypal.createorder.req.Paypal;
import com.hulkhiretech.payments.paypal.createorder.req.PurchaseUnit;
import com.hulkhiretech.payments.paypal.createorder.res.PPOrderResponse;
import com.hulkhiretech.payments.pojo.CreateOrderReq;
import com.hulkhiretech.payments.service.UniqueIdGenerator;
import com.hulkhiretech.payments.util.ErrorUtil;
import com.hulkhiretech.payments.util.JsonUtil;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class CreateOrderHelper {
	
	private final UniqueIdGenerator uniqueIdGenerator;
	
	@Value("${paypal.createOrderUrl}")
	private String paypalCreateOrderUrl;

	private final JsonUtil jsonUtil;

	public HttpRequest prepareCreateOrderRequest(CreateOrderReq createOrderReq, String accessToken) {
		HttpHeaders ourCustomHeaders = new HttpHeaders();
		ourCustomHeaders.setBearerAuth(accessToken);
		ourCustomHeaders.set(Constant.PAY_PAL_REQUEST_ID, 
				uniqueIdGenerator.getUniqueReqId());
		ourCustomHeaders.setContentType(MediaType.APPLICATION_JSON);
		
		String requestBodyJson = prepareRequestBody(createOrderReq);
		log.info("Prepared request body JSON: {}", requestBodyJson);
		
		HttpRequest httpRequest = HttpRequest.builder()   
				.httpMethod(HttpMethod.POST)
				.url(paypalCreateOrderUrl)
				.httpHeaders(ourCustomHeaders)
				.body(requestBodyJson)
				.build();
		return httpRequest;
	}

	private String prepareRequestBody(CreateOrderReq createOrderReq) {
		
		ExperienceContext context = new ExperienceContext();
        context.setPaymentMethodPreference(Constant.IMMEDIATE_PAYMENT_REQUIRED);
        context.setLandingPage(Constant.LOGIN);
        context.setShippingPreference(Constant.NO_SHIPPING);
        context.setUserAction(Constant.PAY_NOW);
        context.setReturnUrl(createOrderReq.getReturnUrl());
        context.setCancelUrl(createOrderReq.getCancelUrl());

        Paypal paypal = new Paypal();
        paypal.setExperienceContext(context);

        PaymentSource paymentSource = new PaymentSource();
        paymentSource.setPaypal(paypal);

        Amount amount = new Amount();
        amount.setCurrencyCode(createOrderReq.getCurrency());
        amount.setValue(String.valueOf(createOrderReq.getAmount()));

        PurchaseUnit unit = new PurchaseUnit();
        unit.setAmount(amount);

        CreateOrderRequest request = new CreateOrderRequest();
        request.setIntent(Constant.CAPTURE);
        request.setPaymentSource(paymentSource);
        request.setPurchaseUnits(Collections.singletonList(unit));

        String reqJson = jsonUtil.toJson(request);
        log.info("Prepared CreateOrderRequest JSON using JsonUtil: {}", reqJson);
        return reqJson;
	}
	
	public PPOrderResponse processHttpResponse(ResponseEntity<String> httpResponse) {
		log.info("Processing HTTP response: status code={}, body={}", 
				httpResponse.getStatusCode(), httpResponse.getBody());

		if (httpResponse.getStatusCode().is2xxSuccessful()) {
			PPOrderResponse responseObj = jsonUtil.fromJson(
					httpResponse.getBody(), PPOrderResponse.class);
			log.info("Parsed PPOrderResponse: {}", responseObj);

			if(responseObj.getId() != null 
					&& responseObj.getStatus() != null 
					&& responseObj.getStatus().equals("PAYER_ACTION_REQUIRED")) {
				log.info("Order created successfully and requires payer action. Order ID: {}, Status: {}", 
						responseObj.getId(), responseObj.getStatus());

				return responseObj;
			}
			
			log.error("Unexpected response from PayPal: missing required fields or status is not PAYER_ACTION_REQUIRED");
			throw new PaypalProviderException(
					ErrorCodeEnum.INVALID_PAYPAL_RESPONSE.getErrorCode(),
					ErrorCodeEnum.INVALID_PAYPAL_RESPONSE.getErrorMessage(),
					HttpStatus.BAD_GATEWAY);
		}
		
		log.error("Failed to create order. PayPal responded with status code: {}, body: {}", 
				httpResponse.getStatusCode(), httpResponse.getBody());
		
		// if 4xx, or 5xx 
		if (httpResponse.getStatusCode().is4xxClientError() 
				|| httpResponse.getStatusCode().is5xxServerError()) {
			log.error("PayPal responded with error status code: {}, body: {}", 
					httpResponse.getStatusCode(), httpResponse.getBody());
			
			PaypalErrorResponse errorResponse = jsonUtil.fromJson(
					httpResponse.getBody(), PaypalErrorResponse.class);
			log.info("Parsed PaypalErrorResponse: {}", errorResponse);
			
			if(errorResponse.getName() != null 
					|| errorResponse.getError() != null) {
				log.info("Valid PayPal error response. Contains expected fields 'name' or 'error'");
				String dynamicErrorMessage = ErrorUtil.generateErrorMessage(
						errorResponse);
				log.info("Generated dynamic error message: {}", dynamicErrorMessage);
				
				throw new PaypalProviderException(
						ErrorCodeEnum.PAYPAL_ERROR.getErrorCode(),
						dynamicErrorMessage,
						HttpStatus.valueOf(httpResponse.getStatusCode().value()));
			}
			log.error("PayPal error response is missing expected fields 'name' or 'error'");
			
		}
		
		log.error("Received unexpected HTTP status code from PayPal: {}, body: {}", 
				httpResponse.getStatusCode(), httpResponse.getBody());
		// 1xx, 3xx, not valid error response.
		throw new PaypalProviderException(
				ErrorCodeEnum.INVALID_PAYPAL_RESPONSE.getErrorCode(),
				ErrorCodeEnum.INVALID_PAYPAL_RESPONSE.getErrorMessage(),
				HttpStatus.BAD_GATEWAY);

	}


}
