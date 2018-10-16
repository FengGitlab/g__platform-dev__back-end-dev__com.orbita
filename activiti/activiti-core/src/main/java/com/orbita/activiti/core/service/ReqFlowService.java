package com.orbita.activiti.core.service;

import com.orbita.activiti.core.exception.NonCurrentTaskException;
import com.orbita.activiti.core.exception.UnauthorizedException;

import java.util.List;
import java.util.Map;

public interface ReqFlowService {

    /**
     * 获取默认的ProcessDefinitionKey，写死在了代码中
     *
     * @return ProcessDefinitionKey
     */
    String getDefaultProcessDefinitionKey();

    /**
     * 启动需求流程
     *
     * @return 流程id
     */
    String startProcess(String assignee);

    /**
     * 获取当前任务ID
     *
     * @param processInstanceId
     * @param taskDefinitionKey
     * @param assignee
     * @return task id
     */
    String getCurrentTaskId(String processInstanceId, String taskDefinitionKey, String assignee)
            throws NonCurrentTaskException, UnauthorizedException;

    /**
     * 完成任务
     *
     * @param taskId 任务id
     * @return 如果该任务存在，则完成该任务并返回true，否则返回false
     */
    Boolean completeTask(String taskId);

    /**
     * 意外终止流程<br>
     * 注：请务必填写原因
     */
    Boolean stopProcess(String processInstanceId, String reason);

    /**
     * 获取意外终止原因
     */
    String getStopReason(String processInstanceId);

    /**
     * 获取流程进度
     */
    Map<String, List<Map<String, String>>> getProcessTrends(String processInstanceId);

}
