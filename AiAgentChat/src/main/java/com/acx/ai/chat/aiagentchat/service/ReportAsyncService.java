package com.acx.ai.chat.aiagentchat.service;

import com.acx.ai.chat.aiagentchat.entity.JobEntity;
import com.acx.ai.chat.aiagentchat.entity.ReportEntity;
import com.acx.ai.chat.aiagentchat.mapper.JobMapper;
import com.acx.ai.chat.aiagentchat.service.impl.ReportServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class ReportAsyncService {

    @Resource
    private JobMapper jobMapper;

    @Resource
    private DeepSeekChatService deepSeekChatService;

    @Resource
    private ReportServiceImpl reportService;

    private String reportHtml = "";

    @Async
    public CompletableFuture<Void> generateReportAsync(String rpid) {
        try {
            LambdaQueryWrapper<ReportEntity> reportEntityLambdaQueryWrapper = new LambdaQueryWrapper<>();
            reportEntityLambdaQueryWrapper.eq(ReportEntity::getRpid, rpid);
            ReportEntity reportEntity = reportService.getOne(reportEntityLambdaQueryWrapper);
            if (reportEntity != null) {
                return CompletableFuture.completedFuture(null);
            }


            LambdaQueryWrapper<JobEntity> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(JobEntity::getRpid, rpid);
            List<JobEntity> jobEntities = jobMapper.selectList(wrapper);
            if (jobEntities == null || jobEntities.isEmpty()){
                return CompletableFuture.completedFuture(null);
            }
            
            String prompt = reportHtml + "\n分析下面的数据，不要js部分，样式只要内联样式。只要代码，不要其余文字。\n" + jobEntities;
            String result = deepSeekChatService.chat(prompt);
            
            Pattern pattern = Pattern.compile("```(?:html)?\\s*([\\s\\S]*?)```", Pattern.CASE_INSENSITIVE);
            Matcher matcher = pattern.matcher(result);
            if (matcher.find()) {
                result = matcher.group(1).trim();
            } else {
                int start = result.indexOf('<');
                if (start != -1) {
                    result = result.substring(start);
                }
            }
            
            ReportEntity reportEntity1 = new ReportEntity();
            reportEntity1.setRpid(rpid);
            reportEntity1.setReport(result);
            reportService.save(reportEntity1);

            System.out.println("报告生成完成，rpid=" + rpid);

        } catch (Exception e) {
            e.printStackTrace();
        }
        return CompletableFuture.completedFuture(null);
    }
}