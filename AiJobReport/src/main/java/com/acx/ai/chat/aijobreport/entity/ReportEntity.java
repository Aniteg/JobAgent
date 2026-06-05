package com.acx.ai.chat.aijobreport.entity;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@TableName("ai_resume_report")
@Data
public class ReportEntity {
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    private String rpid;

    private String report;

    private String createTime;
}
