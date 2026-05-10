package com.process.api;

import com.process.api.vo.ResetJourneyRequestVO;
import com.process.api.vo.ResponseWO;
import com.process.api.vo.TaskInfoVO;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
public class WorkflowController {

    private final WorkflowService workflowService;

    public WorkflowController(WorkflowService workflowService) {
        this.workflowService = workflowService;
    }

    // Mirrors LOS: /program/workflow/tasksForReset?processInstanceId=...&programId=...
    @GetMapping("/program/workflow/tasksForReset")
    public ResponseWO<List<TaskInfoVO>> getTasksForReset(@RequestParam String processInstanceId,
                                                         @RequestParam Long programId) {
        List<TaskInfoVO> allPreviousTasks = workflowService.getAllResettableTasks(processInstanceId, programId);
        return ResponseWO.<List<TaskInfoVO>>builder()
                .status(200)
                .code("previous.tasks.fetched")
                .data(allPreviousTasks)
                .build();
    }

    // Mirrors LOS: POST /program/workflow/reset  body: ResetJourneyRequestVO
    @PostMapping("/program/workflow/reset")
    public Map<String, Object> resetJourney(@RequestBody ResetJourneyRequestVO resetJourneyRequestVO) {
        workflowService.resetJourney(resetJourneyRequestVO.getProcessInstanceId(), resetJourneyRequestVO.getTaskDefinitionKey());
        return Map.of("status", "SUCCESS", "message", "Journey Reset Successful");
    }
}

