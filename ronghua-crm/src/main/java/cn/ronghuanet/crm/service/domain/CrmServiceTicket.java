package cn.ronghuanet.crm.service.domain;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class CrmServiceTicket {

    private Long id;
    private Long tenantId;
    private String ticketNo;
    private String title;
    private String ticketType;
    private String priority;
    private Long customerId;
    private String customerName;
    private Long salesOrderId;
    private Long salesOrderLineId;
    private String productCode;
    private String productName;
    private String serialNo;
    private String batchNo;
    private LocalDate purchaseDate;
    private LocalDate warrantyExpiry;
    private Integer inWarranty;
    private String description;
    private Long ownerId;
    private Long deptId;
    private String ownerName;
    private String status;
    private Integer satisfactionScore;
    private Long reopenOpportunityId;
    private LocalDateTime createTime;
}
