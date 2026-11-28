package cn.ronghuanet.hr.payroll.mapper;

import cn.ronghuanet.hr.payroll.domain.HrPayrollBatch;
import cn.ronghuanet.hr.payroll.query.HrPayrollBatchQuery;
import cn.ronghuanet.basic.base.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface HrPayrollBatchMapper extends BaseMapper<HrPayrollBatch, HrPayrollBatchQuery, HrPayrollBatch> {
}
