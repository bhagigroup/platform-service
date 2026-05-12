package com.dolphin.platform.utility;

import java.io.IOException;

import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import com.dolphin.platform.model.Order;

import com.sendgrid.Method;
import com.sendgrid.Request;
import com.sendgrid.Response;
import com.sendgrid.SendGrid;
import com.sendgrid.helpers.mail.Mail;
import com.sendgrid.helpers.mail.objects.Content;
import com.sendgrid.helpers.mail.objects.Email;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SendGridUtil {
	private final TemplateEngine templateEngine;
	public void sendMail(String toMail, String subject, Order order) throws IOException {
		Email from = new Email("admin@bhagifoods.com");
	    Email to = new Email(toMail);
	    
	    Context context = new Context();
	    context.setVariable("customerName", order.getAddress().getName());
        context.setVariable("orderNumber", order.getId());
        context.setVariable("orderItems", order.getOrderItems());
        context.setVariable("totalAmount", order.getGrandTotal());
        context.setVariable("orderDate", order.getDeliveryDate());
        context.setVariable("shippingAddress", order.getAddress().getAddress());
        context.setVariable("deliverySlot", order.getDeliverySlot().getSlot());
        context.setVariable("deliveryCharges", order.getDeliveryCharges());
        String htmlContent = null;
        if(subject.equalsIgnoreCase("Order Delivered")) {
        	htmlContent = templateEngine.process("order-delivered", context);
        } else if(subject.equalsIgnoreCase("Order Cancelled")) {
        	htmlContent = templateEngine.process("order-cancel", context);
        } else {
        	htmlContent = templateEngine.process("order-confirmation", context);
        }
        
        Content content = new Content("text/html", htmlContent);
	    Mail mail = new Mail(from, subject, to, content);

	    SendGrid sg = new SendGrid("test");
	    Request request = new Request();
	    try {
	      request.setMethod(Method.POST);
	      request.setEndpoint("mail/send");
	      request.setBody(mail.build());
	      Response response = sg.api(request);
	      System.out.println(response.getStatusCode());
	      System.out.println(response.getBody());
	      System.out.println(response.getHeaders());
	    } catch (IOException ex) {
	      throw ex;
	    }
	}
}
