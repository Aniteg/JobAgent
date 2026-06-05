package com.acx.ai.chat.aiagentchat.service.impl;

import com.acx.ai.chat.aiagentchat.entity.JobEntity;
import com.acx.ai.chat.aiagentchat.mapper.JobMapper;
import com.acx.ai.chat.aiagentchat.service.DeepSeekChatService;
import com.acx.ai.chat.aiagentchat.service.JobService;
import com.acx.ai.chat.aiagentchat.service.ReportAsyncService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class JobServiceImpl extends ServiceImpl<JobMapper, JobEntity> implements JobService {

    @Resource
    private ReportAsyncService reportAsyncService;

    @Override
    public List<JobEntity> list(String rpid) {
        LambdaQueryWrapper<JobEntity> jobEntityLambdaQueryWrapper = new LambdaQueryWrapper<>();
        jobEntityLambdaQueryWrapper.eq(JobEntity::getRpid, rpid);
        return this.list(jobEntityLambdaQueryWrapper);
    }

    @Override
    public String report(String rpid) {
        reportAsyncService.generateReportAsync(rpid);
        return "报告生成任务已提交，请稍后查看结果";
    }

}
