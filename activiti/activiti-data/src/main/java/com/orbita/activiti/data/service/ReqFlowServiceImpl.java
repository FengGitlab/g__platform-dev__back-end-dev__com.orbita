package com.orbita.activiti.data.service;

import com.alibaba.dubbo.config.annotation.Service;
import com.orbita.activiti.core.exception.NonCurrentTaskException;
import com.orbita.activiti.core.exception.UnauthorizedException;
import com.orbita.activiti.core.service.ReqFlowService;
import com.orbita.activiti.core.util.DateUtils;
import com.orbita.activiti.core.util.EmptyUtils;
import com.orbita.activiti.core.util.JsonUtils;
import org.activiti.engine.*;
import org.activiti.engine.history.HistoricProcessInstance;
import org.activiti.engine.history.HistoricTaskInstance;
import org.activiti.engine.repository.ProcessDefinition;
import org.activiti.engine.runtime.ProcessInstance;
import org.activiti.engine.task.Task;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

@Service
@Component
public class ReqFlowServiceImpl implements ReqFlowService {

    private static final String PROCESS_DEFINITION_KEY = "ReqFlow";

    @Autowired
    private RuntimeService runtimeService;

    @Autowired
    private TaskService taskService;

    @Autowired
    private RepositoryService repositoryService;

    @Autowired
    private HistoryService historyService;

    @Override
    public String getDefaultProcessDefinitionKey() {
        return PROCESS_DEFINITION_KEY;
    }

    @Override
    public String startProcess(String assignee) {
        ProcessDefinition processDefinition = repositoryService
                .createProcessDefinitionQuery()
                .processDefinitionKey(PROCESS_DEFINITION_KEY)
                .singleResult();
        if (processDefinition != null) {
            Map<String, Object> params = new HashMap<>(1);
            params.put("assignee", assignee);
            return runtimeService.startProcessInstanceByKey(PROCESS_DEFINITION_KEY, params).getId();
        } else {
            return null;
        }
    }

    @Override
    public String getCurrentTaskId(String processInstanceId, String taskDefinitionKey, String assignee) throws NonCurrentTaskException, UnauthorizedException {
        Task task = taskService
                .createTaskQuery()
                .processInstanceId(processInstanceId)
                .taskDefinitionKey(taskDefinitionKey)
                .singleResult();
        if (task == null) {
            throw new NonCurrentTaskException();
        }

        if (!assignee.equals(task.getAssignee())) {
            throw new UnauthorizedException();
        }

        return task.getId();
    }

    @Override
    public Boolean completeTask(String taskId) {
        try {
            taskService.complete(taskId);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public Boolean stopProcess(String processInstanceId, String reason) {
        try {
            if (EmptyUtils.isEmpty(reason)) {
                throw new NullPointerException("Reason should not be null");
            }
            runtimeService.deleteProcessInstance(processInstanceId, reason);
            return true;
        } catch (ActivitiException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public String getStopReason(String processInstanceId) {
        HistoricProcessInstance processInstance = historyService
                .createHistoricProcessInstanceQuery()
                .processInstanceId(processInstanceId)
                .singleResult();
        if (processInstance != null) {
            return processInstance.getDeleteReason();
        } else {
            return null;
        }
    }

    @Override
    public Map<String, List<Map<String, String>>> getProcessTrends(String processInstanceId) {
        ProcessInstance processInstance = runtimeService
                .createProcessInstanceQuery()
                .processInstanceId(processInstanceId)
                .singleResult();
        if (processInstance != null) {
            List<HistoricTaskInstance> finishedTasks = historyService
                    .createHistoricTaskInstanceQuery()
                    .processInstanceId(processInstanceId)
                    .finished()
                    .orderByHistoricTaskInstanceEndTime()
                    .asc()
                    .list();
            List<Map<String, String>> finishedTasksInfo = new ArrayList<>(finishedTasks.size());
            finishedTasks.forEach(task -> {
                Map<String, String> taskInfo = new LinkedHashMap<>();
                taskInfo.put("startTime", DateUtils.formatDate(task.getStartTime(), DateUtils.DEFAULT_TIME_FORMAT));
                taskInfo.put("endTime", DateUtils.formatDate(task.getEndTime(), DateUtils.DEFAULT_TIME_FORMAT));
                taskInfo.put("assignee", task.getAssignee());
                taskInfo.put("name", task.getName());
                taskInfo.put("description", task.getDescription());
                if (processInstance.isEnded()) {
                    taskInfo.put("stopReason", task.getDeleteReason());
                }
                finishedTasksInfo.add(taskInfo);
            });

            List<Task> currentTasks = taskService.createTaskQuery().processInstanceId(processInstanceId).list();
            List<Map<String, String>> currentTasksInfo = new ArrayList<>(finishedTasks.size());
            currentTasks.forEach(task -> {
                Map<String, String> taskInfo = new LinkedHashMap<>();
                taskInfo.put("startTime", DateUtils.formatDate(task.getCreateTime(), DateUtils.DEFAULT_TIME_FORMAT));
                taskInfo.put("assignee", task.getAssignee());
                taskInfo.put("name", task.getName());
                taskInfo.put("description", task.getDescription());
                currentTasksInfo.add(taskInfo);
            });

            Map<String, List<Map<String, String>>> resultMap = new LinkedHashMap<>(2);
            resultMap.put("finished", finishedTasksInfo);
            resultMap.put("current", currentTasksInfo);
            return resultMap;
        } else {
            return null;
        }
    }

}
