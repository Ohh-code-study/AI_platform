package cn.ronghuanet.basic.base;

import cn.ronghuanet.basic.PageQuery;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 单主键表通用 Mapper（持久层基类）。
 *
 * @param <T> 实体类型
 * @param <Q> 查询条件类型
 * @param <V> 查询返回类型，普通表与 T 相同，关联表可为 View Object
 */
public interface BaseMapper<T, Q extends PageQuery, V> {

    List<V> selectPage(Q query);

    long count(Q query);

    V selectById(Long id);

    int insert(T entity);

    int update(T entity);

    int deleteById(Long id);

    int insertBatch(@Param("list") List<T> list);

    int deleteBatch(@Param("ids") List<Long> ids);
}
