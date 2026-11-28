package cn.ronghuanet.crm.payment.mapper;

import cn.ronghuanet.crm.payment.domain.CrmPayment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface CrmPaymentMapper {

    List<CrmPayment> selectPage(@Param("tenantId") Long tenantId,
                                @Param("contractId") Long contractId,
                                @Param("offset") int offset,
                                @Param("pageSize") int pageSize);

    long count(@Param("tenantId") Long tenantId, @Param("contractId") Long contractId);

    BigDecimal sumByContract(@Param("tenantId") Long tenantId, @Param("contractId") Long contractId);

    int insert(CrmPayment payment);
}
