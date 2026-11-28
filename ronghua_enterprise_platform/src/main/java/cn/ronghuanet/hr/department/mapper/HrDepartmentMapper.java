package cn.ronghuanet.hr.department.mapper;

import cn.ronghuanet.hr.department.domain.HrDepartment;
import cn.ronghuanet.hr.department.query.HrDepartmentQuery;
import cn.ronghuanet.basic.base.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface HrDepartmentMapper extends BaseMapper<HrDepartment, HrDepartmentQuery, HrDepartment> {

    java.util.List<HrDepartment> selectAll(@org.apache.ibatis.annotations.Param("tenantId") Long tenantId);

    long countChildren(@org.apache.ibatis.annotations.Param("parentId") Long parentId);
}
