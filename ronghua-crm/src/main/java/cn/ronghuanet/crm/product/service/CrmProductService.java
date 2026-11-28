package cn.ronghuanet.crm.product.service;

import cn.ronghuanet.crm.common.BusinessException;
import cn.ronghuanet.crm.common.PageResult;
import cn.ronghuanet.crm.common.R;
import cn.ronghuanet.crm.common.context.UserContext;
import cn.ronghuanet.crm.common.util.SnowflakeIdGenerator;
import cn.ronghuanet.crm.product.domain.CrmProduct;
import cn.ronghuanet.crm.product.mapper.CrmProductMapper;
import cn.ronghuanet.crm.product.query.CrmProductQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CrmProductService {

    private final CrmProductMapper productMapper;
    private final SnowflakeIdGenerator idGenerator;

    public PageResult<CrmProduct> page(CrmProductQuery query) {
        Long tenantId = requireTenant();
        List<CrmProduct> list = productMapper.selectPage(query, tenantId);
        long total = productMapper.count(query, tenantId);
        return PageResult.of(list, total);
    }

    public List<CrmProduct> options() {
        CrmProductQuery query = new CrmProductQuery();
        query.setPageSize(200);
        query.setEnabled(1);
        return page(query).getList();
    }

    public CrmProduct get(Long id) {
        CrmProduct product = productMapper.selectById(id, requireTenant());
        if (product == null) {
            throw new BusinessException(R.NOT_FOUND_CODE, "产品不存在");
        }
        return product;
    }

    @Transactional(rollbackFor = Exception.class)
    public Long create(CrmProduct product) {
        Long tenantId = requireTenant();
        if (!StringUtils.hasText(product.getProductCode()) || !StringUtils.hasText(product.getName())) {
            throw new BusinessException("产品编码和名称不能为空");
        }
        product.setId(idGenerator.nextId());
        product.setTenantId(tenantId);
        product.setEnabled(product.getEnabled() == null ? 1 : product.getEnabled());
        product.setCanDeliver(product.getCanDeliver() == null ? 1 : product.getCanDeliver());
        product.setProductType(StringUtils.hasText(product.getProductType()) ? product.getProductType() : "PHYSICAL");
        productMapper.insert(product);
        insertPriceIfPresent(product);
        return product.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, CrmProduct product) {
        Long tenantId = requireTenant();
        CrmProduct existing = productMapper.selectById(id, tenantId);
        if (existing == null) {
            throw new BusinessException(R.NOT_FOUND_CODE, "产品不存在");
        }
        product.setId(id);
        product.setTenantId(tenantId);
        productMapper.update(product);
        if (product.getStandardPrice() != null) {
            productMapper.updateCurrentPrice(tenantId, id, product.getStandardPrice(),
                    product.getFloorPrice() == null ? BigDecimal.ZERO : product.getFloorPrice(),
                    product.getCostPrice() == null ? BigDecimal.ZERO : product.getCostPrice(),
                    product.getTaxRate() == null ? BigDecimal.ZERO : product.getTaxRate());
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        int rows = productMapper.deleteById(id, requireTenant());
        if (rows == 0) {
            throw new BusinessException(R.NOT_FOUND_CODE, "产品不存在");
        }
    }

    private void insertPriceIfPresent(CrmProduct product) {
        if (product.getStandardPrice() == null) {
            return;
        }
        productMapper.insertPrice(idGenerator.nextId(), product.getTenantId(), product.getId(),
                product.getStandardPrice(),
                product.getFloorPrice() == null ? BigDecimal.ZERO : product.getFloorPrice(),
                product.getCostPrice() == null ? BigDecimal.ZERO : product.getCostPrice(),
                product.getTaxRate() == null ? BigDecimal.ZERO : product.getTaxRate());
    }

    private Long requireTenant() {
        Long tenantId = UserContext.currentTenantId();
        if (tenantId == null || tenantId == 0L) {
            throw new BusinessException(R.FORBIDDEN_CODE, "CRM 只支持企业租户");
        }
        return tenantId;
    }
}
