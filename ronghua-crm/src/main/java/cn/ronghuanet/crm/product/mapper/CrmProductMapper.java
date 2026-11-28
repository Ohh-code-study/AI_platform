package cn.ronghuanet.crm.product.mapper;

import cn.ronghuanet.crm.product.domain.CrmProduct;
import cn.ronghuanet.crm.product.query.CrmProductQuery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CrmProductMapper {

    List<CrmProduct> selectPage(@Param("q") CrmProductQuery query, @Param("tenantId") Long tenantId);

    long count(@Param("q") CrmProductQuery query, @Param("tenantId") Long tenantId);

    CrmProduct selectById(@Param("id") Long id, @Param("tenantId") Long tenantId);

    int insert(CrmProduct product);

    int update(CrmProduct product);

    int deleteById(@Param("id") Long id, @Param("tenantId") Long tenantId);

    int insertPrice(@Param("id") Long id, @Param("tenantId") Long tenantId,
                    @Param("productId") Long productId, @Param("standardPrice") java.math.BigDecimal standardPrice,
                    @Param("floorPrice") java.math.BigDecimal floorPrice,
                    @Param("costPrice") java.math.BigDecimal costPrice,
                    @Param("taxRate") java.math.BigDecimal taxRate);

    int updateCurrentPrice(@Param("tenantId") Long tenantId, @Param("productId") Long productId,
                           @Param("standardPrice") java.math.BigDecimal standardPrice,
                           @Param("floorPrice") java.math.BigDecimal floorPrice,
                           @Param("costPrice") java.math.BigDecimal costPrice,
                           @Param("taxRate") java.math.BigDecimal taxRate);
}
