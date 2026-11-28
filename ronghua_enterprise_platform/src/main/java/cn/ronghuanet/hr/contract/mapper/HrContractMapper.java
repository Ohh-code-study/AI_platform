package cn.ronghuanet.hr.contract.mapper;

import cn.ronghuanet.hr.contract.domain.HrContract;
import cn.ronghuanet.hr.contract.query.HrContractQuery;
import cn.ronghuanet.basic.base.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface HrContractMapper extends BaseMapper<HrContract, HrContractQuery, HrContract> {
}
