package cn.ronghuanet.crm.order.mapper;

import cn.ronghuanet.crm.order.domain.CrmSalesOrderLine;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CrmSalesOrderLineMapper {

    List<CrmSalesOrderLine> selectByOrder(@Param("tenantId") Long tenantId, @Param("orderId") Long orderId);

    int insert(CrmSalesOrderLine line);
}
