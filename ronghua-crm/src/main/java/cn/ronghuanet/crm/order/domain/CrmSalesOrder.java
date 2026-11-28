package cn.ronghuanet.crm.order.domain;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class CrmSalesOrder {

    private Long id;
    private Long tenantId;
    private String orderNo;
    private Long contractId;
    private Long customerId;
    private String customerName;
    private LocalDate orderDate;
    private BigDecimal totalAmount;
    private String currency;
    private String paymentTerms;
    private String deliveryAddress;
    private String contactName;
    private String contactPhone;
    private String status;
    private Long ownerId;
    private Long deptId;
    private String ownerName;
    private String deptName;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
