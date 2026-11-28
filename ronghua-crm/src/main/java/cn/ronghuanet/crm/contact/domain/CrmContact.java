package cn.ronghuanet.crm.contact.domain;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CrmContact {

    private Long id;
    private Long tenantId;
    private Long customerId;
    private String customerName;
    private String name;
    private String title;
    private Integer gender;
    private byte[] phoneEnc;
    private String phoneHash;
    private String phone;
    private byte[] emailEnc;
    private String email;
    private String wechat;
    private Integer isPrimary;
    private String remark;
    private LocalDateTime createTime;
}
