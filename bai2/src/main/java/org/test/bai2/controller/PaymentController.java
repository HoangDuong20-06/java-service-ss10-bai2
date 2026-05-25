package org.test.bai2.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.test.bai2.dto.AccountDto;
import org.test.bai2.dto.OrderDto;
import org.test.bai2.dto.PaymentDto;
import org.test.bai2.service.PaymentService;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class PaymentController {
    private final PaymentService paymentService;
    @PostMapping("/accounts")
    public ResponseEntity<?> createAccount(@RequestBody AccountDto accountDto) {
        try {
            return ResponseEntity.ok(paymentService.createAccount(accountDto));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    @PostMapping("/orders")
    public ResponseEntity<?> createOrder(@RequestBody OrderDto orderDto) {
        try {
            return ResponseEntity.ok(paymentService.createOrder(orderDto));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    @PostMapping("/payment/pay")
    public ResponseEntity<String> pay(@RequestBody PaymentDto paymentDto) {
        try {
            paymentService.processPayment(paymentDto);
            return ResponseEntity.ok("Thanh toán thành công!");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Lỗi nghiệp vụ: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Lỗi hệ thống: " + e.getMessage());
        }
    }
}
