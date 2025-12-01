package vn.DrinkOrder.Module_Payment.controller;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.databind.JsonNode;

import lombok.RequiredArgsConstructor;
import vn.DrinkOrder.Module_Payment.dto.PaymentRequest;
import vn.DrinkOrder.Module_Payment.dto.PaymentResponse;
import vn.DrinkOrder.Module_Payment.entity.DonHang;
import vn.DrinkOrder.Module_Payment.entity.ThanhToan;
import vn.DrinkOrder.Module_Payment.repository.DonHangRepository;
import vn.DrinkOrder.Module_Payment.repository.ThanhToanRepository;

@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final DonHangRepository donHangRepo;
    private final ThanhToanRepository thanhToanRepo;

    @PostMapping("/create")
    public PaymentResponse createPayment(@RequestBody PaymentRequest request) {
        long finalAmount = request.getAmount();

        DonHang donHang = new DonHang();
        donHang.setTongTien((double) finalAmount);
        donHang.setDaThanhToan(0.0); // Ban đầu chưa trả đồng nào
        donHang.setTrangThaiDonHang("Chua thanh toan");
        donHang.setDanhSachSanPham(request.getOrderDescription());
        donHangRepo.save(donHang);

        final String BANK_BIN = "970418"; 
        final String ACCOUNT_NO = "9624726112005"; 
        String paymentInfo = "DH" + donHang.getId(); 

        String paymentUrl = "https://img.vietqr.io/image/" + BANK_BIN + "-" + ACCOUNT_NO + "-qr_only.png"
                + "?amount=" + finalAmount
                + "&addInfo=" + paymentInfo;

        return new PaymentResponse("OK", "Tao don hang thanh cong", paymentUrl, donHang.getId());
    }

    @GetMapping("/check-status")
    public ResponseEntity<?> checkPaymentStatus(@RequestParam Long donHangId) {
        DonHang donHang = donHangRepo.findById(donHangId)
                .orElseThrow(() -> new RuntimeException("Khong tim thay don hang"));
        
        return ResponseEntity.ok(Map.of(
            "donHangId", donHangId, 
            "status", donHang.getTrangThaiDonHang(),
            "tongTien", donHang.getTongTien(),
            "daThanhToan", donHang.getDaThanhToan() // Trả về số tiền đã tích lũy để Frontend hiển thị
        ));
    }

    @PostMapping("/sepay-callback")
    public ResponseEntity<?> handleSePayWebhook(@RequestBody JsonNode body) {
        try {
            String description = body.get("content").asText(); 
            long amount = body.get("transferAmount").asLong(); 
            Long donHangId = extractOrderId(description);

            if (donHangId != null) {
                DonHang donHang = donHangRepo.findById(donHangId).orElse(null);
                
                // Logic Cộng Dồn: Chỉ xử lý khi đơn chưa hoàn thành
                if (donHang != null && !"Da thanh toan".equals(donHang.getTrangThaiDonHang())) {
                    
                    // 1. Cộng dồn tiền
                    double currentPaid = donHang.getDaThanhToan() == null ? 0 : donHang.getDaThanhToan();
                    currentPaid += amount;
                    donHang.setDaThanhToan(currentPaid);

                    System.out.println(">>> Đơn " + donHangId + ": Khách trả thêm " + amount + ". Tổng đã trả: " + currentPaid + "/" + donHang.getTongTien());

                    // 2. Kiểm tra đủ tiền chưa
                    if (currentPaid >= donHang.getTongTien()) {
                        donHang.setTrangThaiDonHang("Da thanh toan");
                        // Reset hoặc giữ nguyên tùy bạn (Thường giữ nguyên để đối soát)
                        
                        saveHistory(donHang, "VietQR", "Da thanh toan");
                        System.out.println(">>> SUCCESS: Đơn hàng " + donHangId + " hoàn tất.");
                    } else {
                        // Chưa đủ tiền -> Vẫn giữ trạng thái "Chua thanh toan"
                        // Nhưng đã cập nhật daThanhToan -> Frontend sẽ hiển thị thanh tiến trình
                        donHangRepo.save(donHang);
                        System.out.println(">>> PARTIAL: Đơn hàng " + donHangId + " chưa đủ tiền.");
                    }
                    donHangRepo.save(donHang);
                }
            }
            return ResponseEntity.ok(Map.of("success", true));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Error");
        }
    }

    private void saveHistory(DonHang dh, String method, String status) {
        ThanhToan tt = new ThanhToan();
        tt.setDonHang(dh);
        tt.setPhuongThuc(method);
        tt.setTrangThaiThanhToan(status);
        tt.setNgayThanhToan(LocalDateTime.now());
        thanhToanRepo.save(tt);
    }

    private Long extractOrderId(String content) {
        try {
            Pattern pattern = Pattern.compile("DH(\\d+)", Pattern.CASE_INSENSITIVE);
            Matcher matcher = pattern.matcher(content);
            if (matcher.find()) return Long.parseLong(matcher.group(1));
        } catch (Exception e) { return null; }
        return null;
    }
}