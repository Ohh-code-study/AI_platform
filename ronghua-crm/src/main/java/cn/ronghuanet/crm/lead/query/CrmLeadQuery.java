package cn.ronghuanet.crm.lead.query;

import lombok.Data;

@Data
public class CrmLeadQuery {

    private Integer pageNum = 1;
    private Integer pageSize = 10;
    /** my / pool / unassigned / all */
    private String scope = "my";
    private String keyword;
    private String status;
    private String source;

    public int getOffset() {
        int page = pageNum == null || pageNum < 1 ? 1 : pageNum;
        int size = getPageSize();
        return (page - 1) * size;
    }

    public int getPageSize() {
        if (pageSize == null || pageSize < 1) {
            return 10;
        }
        return Math.min(pageSize, 100);
    }
}
