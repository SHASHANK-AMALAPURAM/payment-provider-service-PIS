package com.hulkhiretech.payments.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hulkhiretech.payments.constant.ErrorCodeEnum;
import com.hulkhiretech.payments.exception.PaypalProviderException;
import com.hulkhiretech.payments.pojo.CreateOrderReq;
import com.hulkhiretech.payments.pojo.OrderRes;
import com.hulkhiretech.payments.service.interfaces.OrderService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * REST controller for payment endpoints.
 */
@RestController
@RequestMapping("/v1/orders")
@Slf4j
@RequiredArgsConstructor
public class OrderController {

    // Constructor injection via Lombok's @RequiredArgsConstructor
    private final OrderService orderService;
    
    private Logger logger = LoggerFactory.getLogger(OrderController.class);

    /**
     * Endpoint exposed at GET /order. Calls paymentService.createOrder() and returns the result.
     * Logs start and end of the method.
     */
    @PostMapping
    public ResponseEntity<OrderRes> createOrder(@RequestBody CreateOrderReq createOrderReq) {
        log.info("Start createOrderEndpoint createOrderReq: {}", createOrderReq);
        
        logger.info("Calling orderService.createOrder()...");
        
        String name = "";
        
        if(name == null) {
			throw new PaypalProviderException(
					ErrorCodeEnum.NAME_NULL.getErrorCode(),
					ErrorCodeEnum.NAME_NULL.getErrorMessage(),
					HttpStatus.BAD_REQUEST);
        }
        
        name.length(); // This will throw NullPointerException
        
        
        
        int val1 = 10;
        int val2 = 5;
        
        if(val2 == 0) {
        	throw new PaypalProviderException(
        			ErrorCodeEnum.DIVISION_BY_ZERO.getErrorCode(), 
        			ErrorCodeEnum.DIVISION_BY_ZERO.getErrorMessage(), 
					HttpStatus.BAD_REQUEST);
        }
        
        int div = val1 / val2;
        logger.info("Division result: {}/{}={}", val1, val2, div);
        
        OrderRes response = orderService.createOrder(createOrderReq);
        
        log.info("End createOrderEndpoint, response={}", response);
        
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/{orderId}/capture")
    public String captureOrder(@PathVariable String orderId) {
    	logger.info("captureOrder called with orderId={}", orderId);
		return "captureOrder called with orderId=" + orderId;
	}

}
