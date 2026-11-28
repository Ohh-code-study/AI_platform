package cn.ronghuanet.basic.base;

import cn.ronghuanet.basic.PageQuery;
import cn.ronghuanet.basic.PageResult;
import cn.ronghuanet.basic.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 单主键表通用 Controller（控制层基类）。
 *
 * <p>子类只需声明 {@code @RequestMapping} 与 {@link #getService()}，即可获得
 * 分页、详情、新增、路径 ID 修改、请求体修改、删除六个标准接口。</p>
 *
 * @param <T> 实体类型
 * @param <Q> 查询条件类型
 * @param <V> 查询返回类型
 * @param <S> Service 类型
 */
public abstract class BaseController<T extends BaseEntity, Q extends PageQuery, V,
        S extends BaseService<T, Q, V>> {

    protected abstract S getService();

    @Operation(summary = "分页查询")
    @GetMapping("/page")
    public R<PageResult<V>> page(@Valid @ParameterObject Q query) {
        return R.ok(getService().page(query));
    }

    @Operation(summary = "查询详情")
    @GetMapping("/{id}")
    public R<V> getById(
            @Parameter(description = "主键ID") @PathVariable Long id) {
        return R.ok(getService().getById(id));
    }

    @Operation(summary = "新增")
    @PostMapping
    public R<Long> insert(@Valid @RequestBody T entity) {
        return R.ok(getService().insert(entity));
    }

    @Operation(summary = "修改（路径ID）")
    @PutMapping("/{id}")
    public R<Void> updateById(
            @Parameter(description = "主键ID") @PathVariable Long id,
            @Valid @RequestBody T entity) {
        entity.setId(id);
        getService().update(entity);
        return R.ok();
    }

    @Operation(summary = "修改")
    @PutMapping
    public R<Void> update(@Valid @RequestBody T entity) {
        getService().update(entity);
        return R.ok();
    }

    @Operation(summary = "删除")
    @DeleteMapping("/{id}")
    public R<Void> delete(
            @Parameter(description = "主键ID") @PathVariable Long id) {
        getService().deleteById(id);
        return R.ok();
    }
}
