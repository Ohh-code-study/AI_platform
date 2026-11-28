package cn.ronghuanet.hr.resign.mapper;

import cn.ronghuanet.hr.resign.domain.HrResign;
import cn.ronghuanet.hr.resign.query.HrResignQuery;
import cn.ronghuanet.basic.base.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface HrResignMapper extends BaseMapper<HrResign, HrResignQuery, HrResign> {
}
