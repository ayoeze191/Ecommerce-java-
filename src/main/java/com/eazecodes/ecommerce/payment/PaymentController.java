package com.eazecodes.ecommerce.payment;

import com.eazecodes.ecommerce.common.ApiException;
import com.eazecodes.ecommerce.order.*;
import com.eazecodes.ecommerce.user.User;
import com.eazecodes.ecommerce.user.UserRepository;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Payment boundary. A real provider adapter (Paystack, Stripe, etc.) belongs here;
 * card numbers and CVVs are intentionally never accepted or persisted by this API.
 */
@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    private final PaymentRepository payments;
    private final OrderRepository orders;
    private final UserRepository users;

    public PaymentController(PaymentRepository payments, OrderRepository orders, UserRepository users) {
        this.payments = payments;
        this.orders = orders;
        this.users = users;
    }

    public record CreateRequest(@NotNull Long orderId, @NotBlank String method) {}
    public record Response(Long id, Long orderId, String method, String providerReference,
                           String status, BigDecimal amount, java.time.Instant createdAt,
                           boolean idempotentReplay) {
        static Response of(Payment payment, boolean replay) {
            return new Response(payment.getId(), payment.getOrder().getId(), payment.getMethod(),
                    payment.getProviderReference(), payment.getStatus().name(), payment.getAmount(),
                    payment.getCreatedAt(), replay);
        }
    }

    @PostMapping
    @Transactional
    public ResponseEntity<Response> pay(@AuthenticationPrincipal Jwt jwt,
                                        @RequestHeader("Idempotency-Key") String idempotencyKey,
                                        @Valid @RequestBody CreateRequest request) {
        User customer = currentUser(jwt);
        validateKey(idempotencyKey);

        Payment previous = payments.findByCustomerIdAndIdempotencyKey(customer.getId(), idempotencyKey).orElse(null);
        if (previous != null) {
            if (!previous.getOrder().getId().equals(request.orderId()) || !previous.getMethod().equalsIgnoreCase(request.method())) {
                throw new ApiException(HttpStatus.CONFLICT, "Idempotency-Key was already used for a different payment request");
            }
            return ResponseEntity.ok(Response.of(previous, true));
        }

        PurchaseOrder order = orders.findById(request.orderId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Order not found"));
        if (!order.getUser().getId().equals(customer.getId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "This order belongs to another user");
        }
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new ApiException(HttpStatus.CONFLICT, "Only pending orders can be paid");
        }

        Payment payment = new Payment();
        payment.setCustomer(customer);
        payment.setOrder(order);
        payment.setIdempotencyKey(idempotencyKey);
        payment.setMethod(request.method().trim().toUpperCase());
        payment.setProviderReference("pay_" + UUID.randomUUID().toString().replace("-", ""));
        payment.setAmount(order.getTotal());
        // Replace this capture with a provider API call; do not collect raw card data here.
        payment.setStatus(PaymentStatus.CAPTURED);
        order.setStatus(OrderStatus.PAID);
        Payment saved = payments.save(payment);
        return ResponseEntity.status(HttpStatus.CREATED).body(Response.of(saved, false));
    }

    @GetMapping
    public List<Response> mine(@AuthenticationPrincipal Jwt jwt) {
        return payments.findByCustomerIdOrderByCreatedAtDesc(currentUser(jwt).getId())
                .stream().map(payment -> Response.of(payment, false)).toList();
    }

    @GetMapping("/{id}")
    public Response one(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        Payment payment = payments.findByIdAndCustomerId(id, currentUser(jwt).getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Payment not found"));
        return Response.of(payment, false);
    }

    private User currentUser(Jwt jwt) {
        return users.findByEmailIgnoreCase(jwt.getSubject())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "User not found"));
    }

    private void validateKey(String key) {
        if (key == null || key.isBlank() || key.length() > 255) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Idempotency-Key must be between 1 and 255 characters");
        }
    }
}
