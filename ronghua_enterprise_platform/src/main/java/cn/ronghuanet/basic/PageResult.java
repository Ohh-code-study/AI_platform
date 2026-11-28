package cn.ronghuanet.basic;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 分页返回体：{ list, total }。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "分页结果")
public class PageResult<T> {

    @Schema(description = "当前页数据")
    private List<T> list;

    @Schema(description = "总条数", example = "100")
    private Long total;

    public static <T> PageResult<T> of(List<T> list, long total) {
        return new PageResult<>(list == null ? List.of() : list, total);
    }
}
