package com.process.api;

import com.process.api.vo.TaskInfoVO;
import com.process.api.vo.TaskType;
import org.flowable.bpmn.model.BaseElement;
import org.flowable.bpmn.model.FlowElement;
import org.flowable.bpmn.model.Process;
import org.flowable.bpmn.model.UserTask;
import org.flowable.engine.HistoryService;
import org.flowable.engine.RepositoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.engine.history.HistoricActivityInstance;
import org.flowable.task.api.Task;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class WorkflowServiceImpl implements WorkflowService {

    private final RuntimeService runtimeService;
    private final TaskService taskService;
    private final RepositoryService repositoryService;
    private final HistoryService historyService;

    public WorkflowServiceImpl(RuntimeService runtimeService,
                               TaskService taskService,
                               RepositoryService repositoryService,
                               HistoryService historyService) {
        this.runtimeService = runtimeService;
        this.taskService = taskService;
        this.repositoryService = repositoryService;
        this.historyService = historyService;
    }

    @Override
    public List<TaskInfoVO> getAllResettableTasks(String processInstanceId, Long programId) {
        Task active = taskService.createTaskQuery()
                .processInstanceId(processInstanceId)
                .active()
                .singleResult();
        
//        Task[id=e043f6a2-498e-11f1-9a7c-544810bc0d7a, key=DETAIL, name=Application Detail, processInstanceId=b573ba3c-498e-11f1-9a7c-544810bc0d7a, executionId=b573e14d-498e-11f1-9a7c-544810bc0d7a, processDefinitionId=userApplication:1:a9947b5b-498e-11f1-9a7c-544810bc0d7a]
        
        if (active == null) {
            return List.of();
        }

        // In LOS this uses "workflowCode" from program. In the demo our process id == key.
        String workflowCode = runtimeService.createProcessInstanceQuery()
                .processInstanceId(processInstanceId)
                .singleResult()
                .getProcessDefinitionKey();

        List<TaskInfoVO> previousUserTasks = getAllPreviousUserTasks(processInstanceId, workflowCode);

        // For the demo: allow reset to any completed step (STEP1..STEP4).
        Set<String> allowed = Set.of("STEP1", "STEP2", "STEP3", "STEP4");
        return previousUserTasks.stream()
                .filter(t -> allowed.contains(t.getTaskDefinitionKey()))
                .toList();
    }

    @Override
    public void resetJourney(String processInstanceId, String destinationTaskDefinitionKey) {
        Task active = taskService.createTaskQuery()
                .processInstanceId(processInstanceId)
                .active()
                .singleResult();
        if (active == null) {
            return;
        }

        String source = active.getTaskDefinitionKey();
        runtimeService.createChangeActivityStateBuilder()
                .processInstanceId(processInstanceId)
                .moveActivityIdTo(source, destinationTaskDefinitionKey)
                .changeState();
    }

    private List<TaskInfoVO> getAllPreviousUserTasks(String processInstanceId, String workflowCode) {
        List<HistoricActivityInstance> activityHistory = historyService
                .createHistoricActivityInstanceQuery()
                .processInstanceId(processInstanceId)
                .list();

        List<HistoricActivityInstance> previous = new ArrayList<>(
                activityHistory.stream()
                        .filter(h -> TaskType.USER_TASK.getKey().equals(h.getActivityType()))
                        .toList()
        );

        previous.sort(Comparator.comparing(HistoricActivityInstance::getStartTime));

        // Unique by activity id (like LOS)
        Set<String> unique = new HashSet<>();
        previous.removeIf(h -> !unique.add(h.getActivityId()));

        var procInst = runtimeService.createProcessInstanceQuery()
                .processInstanceId(processInstanceId)
                .singleResult();

        Process process = repositoryService.getBpmnModel(procInst.getProcessDefinitionId())
                .getProcessById(workflowCode);

        Map<String, FlowElement> flowElements = process.getFlowElements().stream()
                .filter(e -> e.getId() != null)
                .collect(Collectors.toMap(BaseElement::getId, Function.identity()));

        List<TaskInfoVO> all = new ArrayList<>();
        for (HistoricActivityInstance h : previous) {
            FlowElement el = flowElements.get(h.getActivityId());
            if (el instanceof UserTask ut) {
                // IMPORTANT: the "name" comes from the BPMN model userTask@name
                all.add(new TaskInfoVO(ut.getName(), ut.getFormKey(), ut.getId(), TaskType.USER_TASK));
            }
        }
        return all;
    }
}

