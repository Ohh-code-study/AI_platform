package cn.ronghuanet.hr.employee.domain;

import cn.ronghuanet.basic.base.TenantEntity;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Data;

@Data
public class HrEmployee implements TenantEntity {

    private Long id;
    private Long tenantId;
    private String empNo;
    private String name;
    private String gender;
    private String phone;
    private String email;
    private String idCard;
    private LocalDate birthday;
    private Long deptId;
    private Long positionId;
    private String jobLevel;
    private Long leaderId;
    private LocalDate hireDate;
    private LocalDate leaveDate;
    private String employStatus;
    private String employType;
    private String education;
    private String school;
    private String major;
    private String emergencyContact;
    private String emergencyPhone;
    private BigDecimal baseSalary;
    private String source;
}
