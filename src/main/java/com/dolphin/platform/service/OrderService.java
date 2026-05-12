package com.dolphin.platform.service;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.dolphin.platform.dto.CartItem;
import com.dolphin.platform.dto.PlaceOrderDto;
import com.dolphin.platform.model.Address;
import com.dolphin.platform.model.Cart;
import com.dolphin.platform.model.DeliverySlot;
import com.dolphin.platform.model.Order;
import com.dolphin.platform.model.OrderStatus;
import com.dolphin.platform.model.Product;
import com.dolphin.platform.model.Variant;
import com.dolphin.platform.repository.AddressRepository;
import com.dolphin.platform.repository.CartRepogitory;
import com.dolphin.platform.repository.DeliverySlotRepo;
import com.dolphin.platform.repository.OrderRepository;
import com.dolphin.platform.repository.ProductRepository;
import com.dolphin.platform.repository.StatusRepository;
import com.dolphin.platform.repository.VariantRepository;
import com.dolphin.platform.request.CartRequest;
import com.dolphin.platform.request.StatusChangeRequest;
import com.dolphin.platform.response.DeliverySlotsResponse;
import com.dolphin.platform.utility.SMSUtil;
import com.dolphin.platform.utility.SendGridUtil;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {
	private final ProductRepository productRepository;
	private final VariantRepository variantRepository;
	private final CartRepogitory cartRepository;
	private final StatusRepository statusRepository;
	private final OrderRepository orderRepository;
	private final DeliverySlotRepo deliverySlotRepo;
	private final AddressRepository addressRepository;
	private final SMSUtil smsUtil;
	private final SendGridUtil sendGridUtil;

	public Cart addToCart(CartRequest request) {
		log.info("inside addToCart...");
		String productId = request.getProductId();
		int quantity = request.getQuantity();
		double total;
		Product product = productRepository.findById(productId).get();
		Variant variant = variantRepository.findById(request.getVariantId()).get();
		Optional<Cart> cartDetails = null;
		if (request.getUserId() != null && !request.getUserId().isEmpty()) {
			cartDetails = cartRepository.findByUserId(request.getUserId());
		} else {
			cartDetails = cartRepository.findById(request.getCartId());
		}
		Cart cart = null;
		double deliveryCharges = 0.0;
		double grandTotal = 0.0;
		if (cartDetails.isPresent()) {
			cart = cartDetails.get();
			cart.getItemList().removeIf(i -> i.getProductId().equalsIgnoreCase(productId));
			if (quantity > 0) {
				log.info("variant....{}", variant);
				double subtotal = quantity * variant.getMrp();
				CartItem cartItem = CartItem.builder().productName(product.getName()).productId(productId)
						.variant(variant).variantId(request.getVariantId()).image(product.getAttachments().get(0))
						.orderQuantity(quantity).subTotal(subtotal).build();
				cart.getItemList().add(cartItem);
			}
			log.info("Cart details..{}", cart);
			total = cart.getItemList().stream().mapToDouble(CartItem::getSubTotal).sum();
			if(total < 700 && cartDetails.get().getItemList().size() > 0) {
				log.info("charge..{}", total);
				deliveryCharges = 49;
			} else {
				deliveryCharges = 0.0;
			}
			grandTotal = total+ deliveryCharges;
			cart.setTotal(total);
			cart.setGrandTotal(grandTotal);
			cart.setDeliveryCharges(deliveryCharges);
			cart = cartRepository.save(cart);
		} else {
			CartItem cartItem = CartItem.builder().productName(product.getName()).productId(productId).variant(variant)
					.variantId(request.getVariantId()).image(product.getAttachments().get(0)).orderQuantity(quantity)
					.subTotal(quantity * variant.getMrp()).build();
			if(cartItem.getSubTotal() <= 599) {
				deliveryCharges = 49;
			} else {
				deliveryCharges = 0.0;
			}
			grandTotal = cartItem.getSubTotal() + deliveryCharges;
			LinkedList<CartItem> cartItemsList = new LinkedList<CartItem>();
			cartItemsList.add(cartItem);
			cart = Cart.builder().itemList(cartItemsList).userId(request.getUserId()).total(cartItem.getSubTotal()).deliveryCharges(deliveryCharges)
					.grandTotal(grandTotal).build();
			cart = cartRepository.save(cart);
			log.info("Cart details....{}", cart);
		}
		return cart;
	}

	public Cart getCartDetails(String userId) {
		Cart cartDetails = cartRepository.findByUserId(userId).get();
		return cartDetails;
	}

	public Order placeOrder(PlaceOrderDto orderDetails) {
		try {
			log.info("orderDetails....{}", orderDetails);
			log.info("cartId....{}", orderDetails.getCartId());
			Cart cartDetails = cartRepository.findById(orderDetails.getCartId()).get();
			log.info("cart...{}", cartDetails);
			log.info("Address..{}", orderDetails.getAddress());
			Order order = Order.builder().orderItems(cartDetails.getItemList()).total(cartDetails.getTotal())
					.status(statusRepository.findByName("Created").get()).address(orderDetails.getAddress())
					.userId(cartDetails.getUserId()).createAt(LocalDateTime.now()).paymentMode(orderDetails.getPaymentMode())
					.deliverySlot(orderDetails.getDeliverySlot()).deliveryDate(orderDetails.getDeliveryDate()).grandTotal(cartDetails.getGrandTotal())
					.paymentTransactionId(orderDetails.getPaymentTransactionId()).razorPayOrderId(orderDetails.getRazorPayOrderId()).deliveryCharges(cartDetails.getDeliveryCharges()).build();
			log.info("userId..." + cartDetails.getUserId());
			if(orderDetails.getIsNewAddress()) {
				Address address = orderDetails.getAddress();
				address.setUserId(cartDetails.getUserId());
				addressRepository.save(address);
			}
			order = orderRepository.save(order);
			order.getOrderItems().parallelStream().forEach(item -> {
				updateInventory(item);
			});
			cartRepository.deleteById(orderDetails.getCartId());
			String to = orderDetails.getAddress().getMobile();
			String body = "Hello, your order at bhagifoods.com confirmed";
			//String response = smsUtil.sendSmsMSG91("91"+to , body);
			String toMail = orderDetails.getAddress().getEmail();
			String subject = "Order Confirmation";
			String adminSubject = "New Order Created";
			
			sendGridUtil.sendMail(toMail, subject, order);
			sendGridUtil.sendMail("bhagifoods@gmail.com", adminSubject, order);
			return order;
		} catch (Exception e) {
			log.info(e.getMessage());
			return null;
		}
	}

	public List<Order> getOrderHistory(String userId) {
		List<Order> orders = orderRepository.findByUserId(userId);
		return orders;
	}

	public List<Order> getAllOrders(String userId) {
		List<Order> orders = orderRepository.findAll();
		return orders;
	}

	public void updateInventory(CartItem item) {
		log.info("Updating inventory...");
		String productId = item.getProductId();
		String variantId = item.getVariantId();
		Product product = productRepository.findById(productId).get();
		Variant variant = variantRepository.findById(variantId).get();
		
		int currentInventory = variant.getInventory();
		log.info("currentInventory...{}", currentInventory);
		log.info("orderQuantity...{}", item.getOrderQuantity());
		variant.setInventory(currentInventory - item.getOrderQuantity());
		Variant updatedVariant = variantRepository.save(variant);
		product.getVariants().removeIf(v -> v.getId().equalsIgnoreCase(variantId));
		product.getVariants().add(updatedVariant);
		productRepository.save(product);
	}

	public OrderStatus createStatus(OrderStatus status) {
		return statusRepository.save(status);
	}

	public DeliverySlotsResponse getAvailableSlots() {
		ZoneId zone = ZoneId.of("Asia/Kolkata");
		LocalDateTime now = LocalDateTime.now(zone);
		log.info("Current time now...{}", now);
		LocalTime fourPm = LocalTime.of(16, 0);
		LocalDate today = LocalDate.now(zone);
		LocalDateTime fourPmToday = LocalDateTime.of(today, fourPm);
		LocalDate deliveryDate;
		DeliverySlotsResponse response = DeliverySlotsResponse.builder().build();
		if (now.isBefore(fourPmToday)) {
			deliveryDate = today.plusDays(1);
			response.setDate(deliveryDate);
		} else {
			deliveryDate = today.plusDays(2);
			response.setDate(deliveryDate);
		}
		List<DeliverySlot> slots = deliverySlotRepo.findAll();
		response.setDeliverySlots(slots);
		return response;
	}

	public DeliverySlot createDeliverySlot(DeliverySlot slot) {
		return deliverySlotRepo.save(slot);
	}
	
	public List<Order> getAllOrders() {
		List<Order> orders = orderRepository.findAll();
		return orders;
	}
	
	public List<Cart> getAllCarts() {
		List<Cart> allCarts = cartRepository.findAll();
		return allCarts;
	}
	
	public String changeOrderStatus(StatusChangeRequest request) {
		try {
			Order order = orderRepository.findById(request.getOrderId()).get();
			OrderStatus status = statusRepository.findById(request.getStatusId()).get();
			order.setStatus(status);
			if(status.getName().equalsIgnoreCase("Delivered")) {
				String to = order.getAddress().getMobile();
				String body = "Hello, your order from bhagifoods.com delivered sucessfully.";
				//smsUtil.sendSms("91"+to , body);
				String toMail = order.getAddress().getEmail();
				String subject = "Order Delivered";
				sendGridUtil.sendMail(toMail, subject, order);
			} else if(status.getName().equalsIgnoreCase("Cancelled")) {
				String to = order.getAddress().getMobile();
				String body = "Hello, your order from bhagifoods.com cancelled.If you paid throgh online, refund will be processed in 3-7 working days.";
				//smsUtil.sendSms("91"+to , body);
				String toMail = order.getAddress().getEmail();
				String subject = "Order Cancelled";
				sendGridUtil.sendMail(toMail, subject, order);
			}
			orderRepository.save(order);
			return "Order Status changed to"+ status.getName();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			return null;
		}
	}
	
	public List<OrderStatus> getAllStatuses() {
		List<OrderStatus> statuses = statusRepository.findAll();
		log.info("Statuses...{}", statuses);
		return statuses;
	}

}
