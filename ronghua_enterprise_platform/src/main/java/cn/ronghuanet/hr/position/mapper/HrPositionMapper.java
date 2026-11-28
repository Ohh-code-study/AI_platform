package cn.ronghuanet.hr.position.mapper;

import cn.ronghuanet.hr.position.domain.HrPosition;
import cn.ronghuanet.hr.position.query.HrPositionQuery;
import cn.ronghuanet.basic.base.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface HrPositionMapper extends BaseMapper<HrPosition, HrPositionQuery, HrPosition> {
}
