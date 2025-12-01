package vn.DrinkOrder.Module_Payment.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "don_hang")
public class DonHang {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Double tongTien; 

    private Double daThanhToan = 0.0; 

    @Column(columnDefinition = "TEXT")
    private String danhSachSanPham;

    private String trangThaiDonHang; 

    private LocalDateTime ngayTao = LocalDateTime.now();
}