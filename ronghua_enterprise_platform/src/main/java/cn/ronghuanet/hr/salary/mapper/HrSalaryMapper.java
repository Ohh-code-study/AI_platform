package cn.ronghuanet.hr.salary.mapper;

import cn.ronghuanet.hr.salary.domain.HrSalary;
import cn.ronghuanet.hr.salary.query.HrSalaryQuery;
import cn.ronghuanet.basic.base.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface HrSalaryMapper extends BaseMapper<HrSalary, HrSalaryQuery, HrSalary> {
}
