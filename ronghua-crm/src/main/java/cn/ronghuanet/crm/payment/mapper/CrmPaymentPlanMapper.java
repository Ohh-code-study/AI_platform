package cn.ronghuanet.crm.payment.mapper;

import cn.ronghuanet.crm.payment.domain.CrmPaymentPlan;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface CrmPaymentPlanMapper {

    List<CrmPaymentPlan> selectByContract(@Param("tenantId") Long tenantId, @Param("contractId") Long contractId);

    CrmPaymentPlan selectById(@Param("id") Long id, @Param("tenantId") Long tenantId);

    List<CrmPaymentPlan> selectOverdue(@Param("tenantId") Long tenantId, @Param("today") LocalDate today);

    int insert(CrmPaymentPlan plan);

    int updateStatus(@Param("id") Long id, @Param("tenantId") Long tenantId, @Param("status") Integer status);
}
