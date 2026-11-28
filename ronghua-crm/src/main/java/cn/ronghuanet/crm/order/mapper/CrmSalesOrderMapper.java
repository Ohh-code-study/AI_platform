package cn.ronghuanet.crm.order.mapper;

import cn.ronghuanet.crm.order.domain.CrmSalesOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CrmSalesOrderMapper {

    List<CrmSalesOrder> selectPage(@Param("tenantId") Long tenantId,
                                   @Param("keyword") String keyword,
                                   @Param("status") String status,
                                   @Param("offset") int offset,
                                   @Param("pageSize") int pageSize);

    long count(@Param("tenantId") Long tenantId,
               @Param("keyword") String keyword,
               @Param("status") String status);

    CrmSalesOrder selectById(@Param("id") Long id, @Param("tenantId") Long tenantId);

    CrmSalesOrder selectByContract(@Param("tenantId") Long tenantId, @Param("contractId") Long contractId);

    int insert(CrmSalesOrder order);
}
