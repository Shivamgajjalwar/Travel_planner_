package com.travelplanner.payment;
import com.travelplanner.dto.common.ApiResponse;
import com.travelplanner.payment.dto.*;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/payments") public class PaymentController {
 private final PaymentService service; public PaymentController(PaymentService service) { this.service=service; }
 @PostMapping("/create-order") public ResponseEntity<ApiResponse<CreateOrderResponse>> create(Authentication auth, @Valid @RequestBody CreateOrderRequest request) { return ResponseEntity.ok(ApiResponse.success("Payment order created.", service.createOrder(auth.getName(), request))); }
 @PostMapping("/verify") public ResponseEntity<ApiResponse<PaymentCompletionResponse>> verify(Authentication auth, @Valid @RequestBody VerifyPaymentRequest request) { return ResponseEntity.ok(ApiResponse.success("Payment verified.", service.verifyPayment(auth.getName(), request))); }
 @GetMapping("/{paymentId}") public ResponseEntity<ApiResponse<ReceiptResponse>> receipt(Authentication auth, @PathVariable String paymentId) { return ResponseEntity.ok(ApiResponse.success("Receipt retrieved.", service.getReceipt(auth.getName(), paymentId))); }
 @GetMapping(value="/{paymentId}/receipt", produces=MediaType.APPLICATION_PDF_VALUE) public ResponseEntity<byte[]> downloadReceipt(Authentication auth, @PathVariable String paymentId) { ReceiptDocument receipt = service.downloadReceipt(auth.getName(), paymentId); return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + receipt.fileName() + "\"").contentType(MediaType.APPLICATION_PDF).body(receipt.content()); }
 @GetMapping("/my-payments") public ResponseEntity<ApiResponse<List<Payment>>> mine(Authentication auth) { return ResponseEntity.ok(ApiResponse.success("Payments retrieved.", service.getUserPayments(auth.getName()))); }
}
