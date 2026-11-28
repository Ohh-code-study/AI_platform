package cn.ronghuanet.hr.transfer.mapper;

import cn.ronghuanet.hr.transfer.domain.HrTransfer;
import cn.ronghuanet.hr.transfer.query.HrTransferQuery;
import cn.ronghuanet.basic.base.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface HrTransferMapper extends BaseMapper<HrTransfer, HrTransferQuery, HrTransfer> {
}
