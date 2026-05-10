package com.process.api;

import com.process.api.vo.TaskInfoVO;

import java.util.List;

public interface WorkflowService {
    List<TaskInfoVO> getAllResettableTasks(String processInstanceId, Long programId);

    void resetJourney(String processInstanceId, String destinationTaskDefinitionKey);
}

