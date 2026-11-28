package cn.ronghuanet.auth.mapper;

import cn.ronghuanet.auth.domain.SysRolePermission;
import cn.ronghuanet.auth.domain.SysRolePermissionVO;
import cn.ronghuanet.auth.query.SysRolePermissionQuery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SysRolePermissionMapper {

    List<SysRolePermissionVO> selectPage(SysRolePermissionQuery query);

    long count(SysRolePermissionQuery query);

    SysRolePermissionVO selectByKey(@Param("roleId") Long roleId,
                                    @Param("permissionId") Long permissionId);

    int insert(SysRolePermission entity);

    int update(SysRolePermission entity);

    int deleteByKey(@Param("roleId") Long roleId,
                    @Param("permissionId") Long permissionId);

    List<Long> selectPermissionIdsByRoleId(@Param("roleId") Long roleId);

    int deleteByRoleId(@Param("roleId") Long roleId);

    int insertBatch(@Param("list") List<SysRolePermission> list);

    int deleteBatch(@Param("list") List<SysRolePermission> list);
}
