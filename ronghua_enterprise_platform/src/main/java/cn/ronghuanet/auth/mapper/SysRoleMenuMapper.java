package cn.ronghuanet.auth.mapper;

import cn.ronghuanet.auth.domain.SysRoleMenu;
import cn.ronghuanet.auth.domain.SysRoleMenuVO;
import cn.ronghuanet.auth.query.SysRoleMenuQuery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SysRoleMenuMapper {

    List<SysRoleMenuVO> selectPage(SysRoleMenuQuery query);

    long count(SysRoleMenuQuery query);

    SysRoleMenuVO selectByKey(@Param("roleId") Long roleId, @Param("menuId") Long menuId);

    int insert(SysRoleMenu entity);

    int update(SysRoleMenu entity);

    int deleteByKey(@Param("roleId") Long roleId, @Param("menuId") Long menuId);

    List<Long> selectMenuIdsByRoleId(@Param("roleId") Long roleId);

    int deleteByRoleId(@Param("roleId") Long roleId);

    int insertBatch(@Param("list") List<SysRoleMenu> list);

    int deleteBatch(@Param("list") List<SysRoleMenu> list);
}
