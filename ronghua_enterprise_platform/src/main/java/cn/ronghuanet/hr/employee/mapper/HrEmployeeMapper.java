package cn.ronghuanet.hr.employee.mapper;

import cn.ronghuanet.hr.employee.domain.HrEmployee;
import cn.ronghuanet.hr.employee.query.HrEmployeeQuery;
import cn.ronghuanet.basic.base.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface HrEmployeeMapper extends BaseMapper<HrEmployee, HrEmployeeQuery, HrEmployee> {

    long countByDept(@org.apache.ibatis.annotations.Param("deptId") Long deptId);
}
