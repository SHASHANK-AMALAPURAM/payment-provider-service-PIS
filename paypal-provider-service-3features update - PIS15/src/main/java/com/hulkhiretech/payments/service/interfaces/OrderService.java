
package com.hulkhiretech.payments.service.interfaces;

import com.hulkhiretech.payments.pojo.CreateOrderReq;
import com.hulkhiretech.payments.pojo.OrderRes;

/**
 * Payment service interface.
 *
 * This interface declares the operations the payment service should provide.
 * Default implementations throw UnsupportedOperationException so that existing
 * implementations may remain unchanged until they provide concrete behavior.
 */
public interface OrderService {

	/**
	 * Create a new order in the payment provider and return an order identifier
	 * or other provider-specific response serialized as a String.
	 * @param createOrderReq 
	 *
	 * @return provider order id or serialized response
	 */
	OrderRes createOrder(CreateOrderReq createOrderReq);

	/**
	 * Capture/confirm a payment for the given order id.
	 *
	 * @param orderId the provider order id to capture
	 * @return capture result or serialized response
	 */
	String captureOrder(String orderId);

}
