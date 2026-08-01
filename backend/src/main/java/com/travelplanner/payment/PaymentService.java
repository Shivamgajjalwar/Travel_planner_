package com.travelplanner.payment;
import com.travelplanner.payment.dto.*;
import java.util.List;
public interface PaymentService { CreateOrderResponse createOrder(String email, CreateOrderRequest request); PaymentCompletionResponse verifyPayment(String email, VerifyPaymentRequest request); List<Payment> getUserPayments(String email); ReceiptResponse getReceipt(String email, String paymentId); ReceiptDocument downloadReceipt(String email, String paymentId); }
