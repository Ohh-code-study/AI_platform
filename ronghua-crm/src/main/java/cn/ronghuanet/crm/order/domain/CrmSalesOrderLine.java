package cn.ronghuanet.crm.order.domain;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class CrmSalesOrderLine {

    private Long id;
    private Long tenantId;
    private Long orderId;
    private Long productId;
    private Long contractItemId;
    private Long opportunityItemId;
    private String productCode;
    private String productName;
    private String productSpec;
    private String productUnit;
    private String productType;
    private Integer canDeliver;
    private Integer warrantyPeriodDays;
    private BigDecimal quantity;
    private BigDecimal unitPrice;
    private BigDecimal discount;
    private BigDecimal taxRate;
    private BigDecimal amount;
    private BigDecimal costPriceSnapshot;
    private LocalDate deliveryDate;
    private LocalDate warrantyExpiry;
    private String serialNo;
    private String batchNo;
    private BigDecimal deliveredQty;
    private BigDecimal undeliveredQty;
    private BigDecimal returnedQty;
    private BigDecimal receivedAmount;
    private BigDecimal remainingAmount;
    private Integer sort;
    private String remark;
}
