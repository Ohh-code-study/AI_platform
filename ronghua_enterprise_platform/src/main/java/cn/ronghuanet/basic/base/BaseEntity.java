package cn.ronghuanet.basic.base;

/**
 * 单主键实体公共契约。
 *
 * <p>所有以 {@code id} 作为唯一主键的实体都实现本接口，供通用 Controller / Service
 * 在不知道具体类型的情况下读写主键。</p>
 */
public interface BaseEntity {

    Long getId();

    void setId(Long id);
}
