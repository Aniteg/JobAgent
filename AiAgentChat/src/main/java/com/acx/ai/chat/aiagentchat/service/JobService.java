package com.acx.ai.chat.aiagentchat.service;

import com.acx.ai.chat.aiagentchat.entity.JobEntity;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface JobService extends IService<JobEntity> {

    List<JobEntity> list(String rpid);

    String report(String rpid);
}
