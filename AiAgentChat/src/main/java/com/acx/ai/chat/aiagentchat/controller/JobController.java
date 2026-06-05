package com.acx.ai.chat.aiagentchat.controller;

import com.acx.ai.chat.aiagentchat.common.Result;
import com.acx.ai.chat.aiagentchat.entity.JobEntity;
import com.acx.ai.chat.aiagentchat.service.impl.JobServiceImpl;
import org.apache.ibatis.annotations.Param;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@RequestMapping("/job")
public class JobController {

    @Resource
    private JobServiceImpl jobService;

    @PostMapping("/do")
    public Result<Object> doJob(@RequestBody JobEntity jobEntity) {
        Result<Object> result = new Result<>();
        jobService.save(jobEntity);
        return result.success();
    }

    @GetMapping("/do")
    public Result<Object> list() {
        Result<Object> result = new Result<>();
        return result.success(jobService.list());
    }

    @GetMapping("/report")
    public Result<Object> report(@RequestParam("rpid") String rpid) {
        Result<Object> result = new Result<>();
        return result.success(jobService.report(rpid));
    }
}
