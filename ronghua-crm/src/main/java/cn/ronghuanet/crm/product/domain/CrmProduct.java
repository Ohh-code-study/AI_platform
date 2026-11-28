package cn.ronghuanet.crm.product.domain;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CrmProduct {

    private Long id;
    private Long tenantId;
    private String productCode;
    private String name;
    private String productType;
    private String spec;
    private String unit;
    private Integer enabled;
    private Integer canDeliver;
    private Integer deliveryCycleDays;
    private Integer warrantyPeriodDays;
    private Integer serialRequired;
    private Integer batchRequired;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    private BigDecimal standardPrice;
    private BigDecimal floorPrice;
    private BigDecimal costPrice;
    private BigDecimal taxRate;
}
