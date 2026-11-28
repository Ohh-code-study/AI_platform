package cn.ronghuanet.org.mapper;

import cn.ronghuanet.basic.base.BaseMapper;
import cn.ronghuanet.org.domain.OrgImportTask;
import cn.ronghuanet.org.query.OrgImportTaskQuery;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrgImportTaskMapper extends BaseMapper<OrgImportTask, OrgImportTaskQuery, OrgImportTask> {
}
