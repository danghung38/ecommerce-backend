package com.danghung.ecommerce.dto.response;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderReturnExportResponse {

    @ExcelProperty("Return ID")
    private String id;

    @ExcelProperty("Order ID")
    private String orderId;

    @ExcelProperty("Tracking Number")
    private String trackingNumber;

    @ExcelProperty("Recipient Name")
    private String recipientName;

    @ExcelProperty("Recipient Phone")
    private String recipientPhone;

    @ExcelProperty("Origin Type")
    private String originType;

    @ExcelProperty("Reason")
    private String reason;

    @ExcelProperty("Rejection Reason")
    private String rejectionReason;

    @ExcelProperty("Refund Amount")
    private BigDecimal refundAmount;

    @ExcelProperty("Status")
    private String status;

    @ExcelProperty("Created At")
    private String createdAt;
}
