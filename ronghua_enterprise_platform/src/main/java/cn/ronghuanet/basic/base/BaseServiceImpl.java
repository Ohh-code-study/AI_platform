package cn.ronghuanet.basic.base;

import cn.ronghuanet.basic.BusinessException;
import cn.ronghuanet.basic.PageQuery;
import cn.ronghuanet.basic.PageResult;
import cn.ronghuanet.basic.R;
import cn.ronghuanet.basic.context.UserContext;
import cn.ronghuanet.basic.util.SnowflakeIdGenerator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.function.Supplier;

/**
 * 单主键表通用 Service 实现。
 *
 * <p>统一封装分页、详情、新增、修改、删除及批量操作。资源差异通过以下钩子扩展：</p>
 * <ul>
 *     <li>{@link #applyInsertDefaults(Object)}：新增默认值（ID、租户、业务默认状态）</li>
 *     <li>{@link #beforeInsert(Object)} / {@link #afterInsert(Object)}：新增前后处理</li>
 *     <li>{@link #beforeUpdate(Object)} / {@link #afterUpdate(Object)}：修改前后处理</li>
 *     <li>{@link #afterPage(List)} / {@link #afterGet(Object)}：查询结果补充关联字段</li>
 *     <li>{@link #beforeDeleteById(Long)} / {@link #afterDeleteById(Long)} / {@link #beforeDeleteBatch(List)}：删除前后处理</li>
 * </ul>
 *
 * @param <T> 实体类型
 * @param <Q> 查询条件类型
 * @param <V> 查询返回类型
 * @param <M> Mapper 类型
 */
public abstract class BaseServiceImpl<T extends BaseEntity, Q extends PageQuery, V, M extends BaseMapper<T, Q, V>>
        implements BaseService<T, Q, V> {

    protected final M mapper;
    protected final SnowflakeIdGenerator idGenerator;
    protected final Supplier<Q> querySupplier;

    @Value("${app.default-tenant-id:0}")
    protected Long defaultTenantId;

    protected BaseServiceImpl(M mapper, SnowflakeIdGenerator idGenerator, Supplier<Q> querySupplier) {
        this.mapper = mapper;
        this.idGenerator = idGenerator;
        this.querySupplier = querySupplier;
    }

    /** 非自增表使用雪花 ID；自增表覆盖返回 {@code false}。 */
    protected boolean useSnowflakeId() {
        return true;
    }

    /** 资源中文名，用于统一拼接“不存在”提示。 */
    protected abstract String entityName();

    protected String notFoundMessage() {
        return entityName() + "不存在";
    }

    protected String notFoundOrDeletedMessage() {
        return entityName() + "不存在或已删除";
    }

    /** 新增默认值：主键、租户，子类覆盖时先调用 {@code super}。 */
    protected void applyInsertDefaults(T entity) {
        if (useSnowflakeId() && entity.getId() == null) {
            entity.setId(idGenerator.nextId());
        }
        if (entity instanceof TenantEntity tenantEntity) {
            Long currentTenantId = UserContext.currentTenantId();
            if (currentTenantId != null && currentTenantId != 0L) {
                // 非平台用户新增数据时强制落到自己的租户
                tenantEntity.setTenantId(currentTenantId);
            } else if (tenantEntity.getTenantId() == null) {
                tenantEntity.setTenantId(defaultTenantId);
            }
        }
    }

    /** 分页查询前按当前登录租户收窄；平台租户 0 保持跨租户视角。 */
    protected void applyTenantScope(Q query) {
        Long currentTenantId = UserContext.currentTenantId();
        if (currentTenantId == null || currentTenantId == 0L) {
            return;
        }
        if (query instanceof TenantScopedQuery tenantQuery) {
            tenantQuery.setTenantId(currentTenantId);
        }
    }

    /** 详情/删除读取时校验租户归属。 */
    protected void checkTenantReadable(Object view) {
        Long currentTenantId = UserContext.currentTenantId();
        if (currentTenantId == null || currentTenantId == 0L) {
            return;
        }
        if (view instanceof TenantEntity tenantEntity
                && tenantEntity.getTenantId() != null
                && !currentTenantId.equals(tenantEntity.getTenantId())) {
            throw new BusinessException(R.FORBIDDEN_CODE, "无权访问其他租户数据");
        }
    }

    /** 修改时校验租户归属；实体未带租户时回查一次。 */
    protected void checkTenantWritable(T entity) {
        Long currentTenantId = UserContext.currentTenantId();
        if (currentTenantId == null || currentTenantId == 0L) {
            return;
        }
        if (entity instanceof TenantEntity tenantEntity && tenantEntity.getTenantId() != null) {
            if (!currentTenantId.equals(tenantEntity.getTenantId())) {
                throw new BusinessException(R.FORBIDDEN_CODE, "无权修改其他租户数据");
            }
            return;
        }
        V existing = mapper.selectById(entity.getId());
        if (existing != null) {
            checkTenantReadable(existing);
        }
    }

    protected void beforeInsert(T entity) {
    }

    protected void afterInsert(T entity) {
    }

    protected void afterInsertBatch(List<T> list) {
    }

    protected void beforeUpdate(T entity) {
    }

    protected void afterUpdate(T entity) {
    }

    protected void beforeDeleteById(Long id) {
    }

    protected void afterDeleteById(Long id) {
    }

    protected void beforeDeleteBatch(List<Long> ids) {
    }

    protected void afterPage(List<V> list) {
    }

    protected void afterGet(V view) {
    }

    @Override
    public PageResult<V> page(Q query) {
        Q condition = query == null ? querySupplier.get() : query;
        condition.normalize();
        applyTenantScope(condition);
        long total = mapper.count(condition);
        if (total == 0) {
            return PageResult.of(List.of(), 0);
        }
        List<V> list = mapper.selectPage(condition);
        afterPage(list);
        return PageResult.of(list, total);
    }

    @Override
    public V getById(Long id) {
        V view = mapper.selectById(id);
        if (view == null) {
            throw new BusinessException(R.NOT_FOUND_CODE, notFoundMessage());
        }
        checkTenantReadable(view);
        afterGet(view);
        return view;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long insert(T entity) {
        applyInsertDefaults(entity);
        beforeInsert(entity);
        mapper.insert(entity);
        afterInsert(entity);
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(T entity) {
        if (entity.getId() == null) {
            throw new BusinessException("id 不能为空");
        }
        checkTenantWritable(entity);
        beforeUpdate(entity);
        int rows = mapper.update(entity);
        if (rows == 0) {
            throw new BusinessException(R.NOT_FOUND_CODE, notFoundOrDeletedMessage());
        }
        afterUpdate(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteById(Long id) {
        V existing = mapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(R.NOT_FOUND_CODE, notFoundOrDeletedMessage());
        }
        checkTenantReadable(existing);
        beforeDeleteById(id);
        int rows = mapper.deleteById(id);
        if (rows == 0) {
            throw new BusinessException(R.NOT_FOUND_CODE, notFoundOrDeletedMessage());
        }
        afterDeleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void insertBatch(List<T> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        for (T entity : list) {
            applyInsertDefaults(entity);
        }
        mapper.insertBatch(list);
        afterInsertBatch(list);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBatch(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        beforeDeleteBatch(ids);
        mapper.deleteBatch(ids);
    }
}
