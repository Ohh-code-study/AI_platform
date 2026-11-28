package cn.ronghuanet.crm.customer.domain;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CrmCustomer {

    private Long id;
    private Long userId;
    private String name;
    private String phone;
    private String email;
    private Integer gender;
    private String city;
    private Long ownerId;
    private Long deptId;
    private String ownerName;
    private String deptName;
    private String tags;
    private String poolStatus;
    private BigDecimal creditLimit;
    private String paymentTerms;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
