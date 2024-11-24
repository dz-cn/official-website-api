package weilai.team.officialWebSiteApi.entity.recruit.VO;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.alibaba.excel.annotation.write.style.HeadStyle;
import com.alibaba.excel.enums.poi.FillPatternTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * @author lzw
 * @date 2024/11/22 9:51
 * @description 作用： 结果的导出
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
//IndexedColors.RED.getIndex()
@HeadStyle(fillPatternType  = FillPatternTypeEnum.SOLID_FOREGROUND, fillForegroundColor = 49)
public class RecruitResultExcelVO {

    @ExcelProperty({"面试结果","姓名"})
    private String name;

    @ExcelProperty({"面试结果","班级"})
    private String clazz;

    @ExcelProperty({"面试结果","日期"})
    private String updateTime;

    @ExcelProperty({"面试结果","录取状态 "})
    String interviewStatus;




}
