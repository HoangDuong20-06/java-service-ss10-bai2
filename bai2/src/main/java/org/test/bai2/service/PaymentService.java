package org.test.bai2.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.test.bai2.dto.AccountDto;
import org.test.bai2.dto.OrderDto;
import org.test.bai2.dto.PaymentDto;
import org.test.bai2.modal.Order;
import org.test.bai2.modal.User;
import org.test.bai2.modal.UserAccount;
import org.test.bai2.repository.OrderRepository;
import org.test.bai2.repository.UserAccountRepository;
import org.test.bai2.repository.UserRepository;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private final UserRepository userRepository;
    private final UserAccountRepository accountRepository;
    private final OrderRepository orderRepository;
    public UserAccount createAccount(AccountDto dto) {
        User user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy User với ID: " + dto.getUserId()));

        UserAccount account = new UserAccount();
        account.setUser(user);
        account.setBalance(dto.getBalance());
        return accountRepository.save(account);
    }
    public Order createOrder(OrderDto dto) {
        User user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy User với ID: " + dto.getUserId()));

        Order order = new Order();
        order.setUser(user);
        order.setTotalAmount(dto.getTotalAmount());
        order.setStatus("PENDING");
        return orderRepository.save(order);
    }
    @Transactional(rollbackFor = Exception.class)
    public void processPayment(PaymentDto dto) {
        log.info("Bắt đầu xử lý thanh toán đơn hàng ID: {} cho Người dùng ID: {}", dto.getOrderId(), dto.getUserId());

        if (dto.getAmount() != null && dto.getAmount() == 9999.0) {
            RuntimeException dbException = new RuntimeException("Đứt kết nối DB - Hệ thống sập phản hồi!");
            log.error("LỖI HỆ THỐNG NGHIÊM TRỌNG: Không thể kết nối tới cơ sở dữ liệu khi xử lý đơn hàng {}", dto.getOrderId(), dbException);
            throw dbException; // Ném ra ngoài để Transaction tự động Rollback
        }
        Order order = orderRepository.findById(dto.getOrderId()).orElse(null);
        if (order == null) {
            log.warn("CẢNH BÁO: Thanh toán thất bại. Đơn hàng ID {} không tồn tại trong hệ thống.", dto.getOrderId());
            throw new IllegalArgumentException("Đơn hàng không tồn tại.");
        }
        UserAccount account = accountRepository.findByUserId(dto.getUserId()).orElse(null);
        if (account == null) {
            log.warn("CẢNH BÁO: Thanh toán thất bại. Tài khoản của Người dùng ID {} không tồn tại.", dto.getUserId());
            throw new IllegalArgumentException("Tài khoản người dùng không tồn tại.");
        }
        if (!order.getUser().getId().equals(dto.getUserId())) {
            log.warn("CẢNH BÁO: Hành vi bất thường! Người dùng ID {} cố tình thanh toán cho đơn hàng ID {} thuộc về người khác.",
                    dto.getUserId(), order.getId());
            throw new IllegalArgumentException("Bạn không có quyền thanh toán cho đơn hàng này.");
        }
        if ("PAID".equals(order.getStatus())) {
            log.warn("CẢNH BÁO: Đơn hàng ID {} đã được thanh toán từ trước. Không thực hiện lại.", order.getId());
            throw new IllegalArgumentException("Đơn hàng này đã được thanh toán.");
        }
        if (account.getBalance() < dto.getAmount()) {
            log.warn("CẢNH BÁO: Giao dịch bị từ chối. Người dùng ID {} không đủ số dư. Hiện tại: {}, Yêu cầu: {}",
                    dto.getUserId(), account.getBalance(), dto.getAmount());
            throw new IllegalArgumentException("Số dư tài khoản không đủ.");
        }
        account.setBalance(account.getBalance() - dto.getAmount());
        order.setStatus("PAID");
        accountRepository.save(account);
        orderRepository.save(order);
        log.info("THÀNH CÔNG: Đơn hàng ID {} đã được thanh toán thành công. Trạng thái: PAID. Số dư mới: {}",
                order.getId(), account.getBalance());
    }
}
