package cn.ronghuanet.basic.base;

import cn.ronghuanet.basic.PageQuery;
import cn.ronghuanet.basic.PageResult;

import java.util.List;

/**
 * 单主键表通用 Service（业务层基类）。
 *
 * <p>各资源 Service 只需继承本接口并声明具体泛型，无需重复七个基础方法。</p>
 *
 * @param <T> 实体类型
 * @param <Q> 查询条件类型
 * @param <V> 查询返回类型，普通表与 T 相同
 */
public interface BaseService<T, Q extends PageQuery, V> {

    PageResult<V> page(Q query);

    V getById(Long id);

    Long insert(T entity);

    void update(T entity);

    void deleteById(Long id);

    void insertBatch(List<T> list);

    void deleteBatch(List<Long> ids);
}
