package cn.ronghuanet.crm.activity.query;

import lombok.Data;

@Data
public class CrmActivityQuery {

    private Integer pageNum = 1;
    private Integer pageSize = 10;
    private String keyword;
    private String status;

    public int getOffset() {
        int page = pageNum == null || pageNum < 1 ? 1 : pageNum;
        return (page - 1) * getPageSize();
    }

    public int getPageSize() {
        if (pageSize == null || pageSize < 1) {
            return 10;
        }
        return Math.min(pageSize, 200);
    }
}
