package cn.ronghuanet.crm.contract.domain;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class CrmContract {

    private Long id;
    private Long tenantId;
    private String contractNo;
    private String name;
    private Long customerId;
    private String customerName;
    private Long opportunityId;
    private BigDecimal amount;
    private String currency;
    private String status;
    private LocalDate signDate;
    private LocalDate startDate;
    private LocalDate endDate;
    private Long ownerId;
    private Long deptId;
    private String ownerName;
    private String deptName;
    private String approvalInstanceId;
    private Long signedFileId;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
