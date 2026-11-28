package cn.ronghuanet.basic;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

/**
 * 分页查询基类：pageNum 从 1 开始，pageSize 最大 200。
 */
@Data
@Schema(description = "分页查询基类")
public class PageQuery {

    @Schema(description = "页码，从1开始", example = "1")
    @Min(value = 1, message = "页码最小为 1")
    private Integer pageNum = 1;

    @Schema(description = "每页条数，最大200", example = "10")
    @Min(value = 1, message = "每页条数最小为 1")
    @Max(value = 200, message = "每页条数最大为 200")
    private Integer pageSize = 10;

    /**
     * MyBatis 分页 SQL 使用 LIMIT #{offset}, #{pageSize}。
     */
    @JsonIgnore
    public int getOffset() {
        int currentPage = pageNum == null || pageNum < 1 ? 1 : pageNum;
        int size = pageSize == null || pageSize < 1 ? 10 : Math.min(pageSize, 200);
        return (currentPage - 1) * size;
    }

    public void normalize() {
        if (pageNum == null || pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = 10;
        }
        if (pageSize > 200) {
            pageSize = 200;
        }
    }
}
