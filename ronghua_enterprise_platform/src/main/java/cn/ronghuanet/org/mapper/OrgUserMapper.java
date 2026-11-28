package cn.ronghuanet.org.mapper;

import cn.ronghuanet.basic.base.BaseMapper;
import cn.ronghuanet.org.domain.OrgUser;
import cn.ronghuanet.org.query.OrgUserQuery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface OrgUserMapper extends BaseMapper<OrgUser, OrgUserQuery, OrgUser> {

    OrgUser selectByTenantIdAndUsername(@Param("tenantId") Long tenantId,
                                        @Param("username") String username);

    OrgUser selectPendingAdminByTenantId(@Param("tenantId") Long tenantId);

    List<OrgUser> selectListByUsername(@Param("username") String username);
}
