package com.dolphin.platform.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.dolphin.platform.dto.PlaceOrderDto;
import com.dolphin.platform.model.Cart;
import com.dolphin.platform.model.DeliverySlot;
import com.dolphin.platform.model.Order;
import com.dolphin.platform.model.OrderStatus;
import com.dolphin.platform.request.CartRequest;
import com.dolphin.platform.request.StatusChangeRequest;
import com.dolphin.platform.response.DeliverySlotsResponse;
import com.dolphin.platform.service.OrderService;
import com.dolphin.platform.utility.RazorpayUtil;

import lombok.AllArgsConstructor;

@RestController
@AllArgsConstructor
@RequestMapping("/api/v1/order")
@CrossOrigin(origins = {"http://localhost", "http://localhost:3001", "http://bhagifoods.com", "https://theseafoodmart.com", "http://49.207.5.51", "https://bhagifoods.com"}, allowCredentials = "true")
public class OrderController {
	private final OrderService orderService;
	private final RazorpayUtil razorpayUtil;
	@PostMapping("/add-to-cart")
	public ResponseEntity<Cart> addToCart(@RequestBody CartRequest request) {
		Cart response = orderService.addToCart(request);
		return ResponseEntity.ok(response);
	}
	@GetMapping("/get-cart-details/{userId}")
	public ResponseEntity<Cart> getCartDetails(@PathVariable String userId){
		Cart response = orderService.getCartDetails(userId);
		return ResponseEntity.ok(response);
	}
	
	@PostMapping("/place-order")
	public ResponseEntity<Order> placeOrder(@RequestBody PlaceOrderDto orderDetails){
		Order response = orderService.placeOrder(orderDetails);
		return ResponseEntity.ok(response);
	}
	
	@GetMapping("/get-order-history/{userId}")
	public ResponseEntity<List<Order>> getOrderHistory(@PathVariable String userId){
		List<Order> response = orderService.getOrderHistory(userId);
		return ResponseEntity.ok(response);
	}
	
	@PostMapping("/create-status")
    public ResponseEntity<OrderStatus> createStatus(@RequestBody OrderStatus status) {
		OrderStatus createdStatus = orderService.createStatus(status);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdStatus);
    }
	
	@PostMapping("/create-order")
    public String createOrder(@RequestParam double amount , @RequestParam String currency){
        try {
            return razorpayUtil.createOrder(amount, currency, "recepient_100");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
	
	@PostMapping("/create-delivery-slot")
    public ResponseEntity<DeliverySlot> createDeliverySlot(@RequestBody DeliverySlot status) {
		DeliverySlot createdSlot = orderService.createDeliverySlot(status);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdSlot);
    }
	
	@GetMapping("/get-delivery-slots")
	public ResponseEntity<DeliverySlotsResponse> getAvailableSlots() {
		DeliverySlotsResponse slots = orderService.getAvailableSlots();
        return ResponseEntity.status(HttpStatus.CREATED).body(slots);
    } 
	
	@GetMapping("/get-all-orders")
	public ResponseEntity<List<Order>> getAllOrders(){
		List<Order> response = orderService.getAllOrders();
		return ResponseEntity.ok(response);
	}
	
	@GetMapping("/get-all-statuses")
	public ResponseEntity<List<OrderStatus>> getAllStatuses(){
		List<OrderStatus> response = orderService.getAllStatuses();
		return ResponseEntity.ok(response);
	}
	@PostMapping("/status-change")
	public ResponseEntity<String> changeStatus(@RequestBody StatusChangeRequest request){
		String response = orderService.changeOrderStatus(request);
		return ResponseEntity.ok(response);
	}
	
	@GetMapping("/get-all-carts")
	public ResponseEntity<List<Cart>> getAllCarts(){
		List<Cart> response = orderService.getAllCarts();
		return ResponseEntity.ok(response);
	}

}
