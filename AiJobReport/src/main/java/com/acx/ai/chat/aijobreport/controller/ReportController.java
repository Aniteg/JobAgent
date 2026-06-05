package com.acx.ai.chat.aijobreport.controller;

import com.acx.ai.chat.aijobreport.common.Result;
import com.acx.ai.chat.aijobreport.entity.ReportEntity;
import com.acx.ai.chat.aijobreport.service.impl.ReportServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("/report")
public class ReportController {

    @Resource
    private ReportServiceImpl reportService;

    @PostMapping("/boss")
    public Result<Object> bossReport(@Param("rpid") String rpid) {
        LambdaQueryWrapper<ReportEntity> reportEntityLambdaQueryWrapper = new LambdaQueryWrapper<>();
        reportEntityLambdaQueryWrapper.eq(ReportEntity::getRpid, rpid);
        ReportEntity reportEntity = reportService.getOne(reportEntityLambdaQueryWrapper);
        reportEntity.setId(0);
        return new Result<Object>().success(reportEntity);
    }
}
