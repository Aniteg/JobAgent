package com.acx.ai.chat.aiagentchat.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("ai_resume_job")
public class JobEntity {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String jobTitle;

    private String salaryRange;

    private String workLocation;

    private String requiredExperience;

    private String educationRequirement;

    private String jobDescription;

    private String companyName;

    private String jobType;

    private String skillsRequired;

    private String benefits;

    private String recruiterContact;

    private String rpid;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

}