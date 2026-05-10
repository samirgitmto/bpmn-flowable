package com.process.web;

import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.task.api.Task;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
public class UserApplicationController {

    private static final String PROCESS_KEY = "userApplication";

    private static final String STEP1 = "STEP1";
    private static final String STEP2 = "STEP2";
    private static final String STEP3 = "STEP3";
    private static final String STEP4 = "STEP4";
    private static final String DETAIL = "DETAIL";

    private final RuntimeService runtimeService;
    private final TaskService taskService;

    public UserApplicationController(RuntimeService runtimeService, TaskService taskService) {
        this.runtimeService = runtimeService;
        this.taskService = taskService;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/app";
    }

    @GetMapping("/app")
    public String appHome(Model model) {
        model.addAttribute("hasInstance", false);
        return "app-home";
    }

    @PostMapping("/app/start")
    public String start() {
        var instance = runtimeService.startProcessInstanceByKey(PROCESS_KEY);
        return "redirect:/app/task?processInstanceId=" + instance.getId();
    }

    @GetMapping("/app/task")
    public String currentTask(@RequestParam String processInstanceId, Model model) {
        Task task = taskService.createTaskQuery()
                .processInstanceId(processInstanceId)
                .singleResult();

        if (task == null) {
            model.addAttribute("processInstanceId", processInstanceId);
            model.addAttribute("variables", runtimeService.getVariables(processInstanceId));
            return "completed";
        }

        String taskKey = task.getTaskDefinitionKey();
        model.addAttribute("processInstanceId", processInstanceId);
        model.addAttribute("taskId", task.getId());
        model.addAttribute("taskName", task.getName());
        model.addAttribute("taskKey", taskKey);
        model.addAttribute("variables", runtimeService.getVariables(processInstanceId));

        if (DETAIL.equals(taskKey)) {
            return "detail";
        }

        return switch (taskKey) {
            case STEP1 -> "step1";
            case STEP2 -> "step2";
            case STEP3 -> "step3";
            case STEP4 -> "step4";
            default -> "unknown-task";
        };
    }

    @PostMapping("/app/task/{taskId}/complete")
    public String completeTask(@PathVariable String taskId,
                               @RequestParam String processInstanceId,
                               @RequestParam Map<String, String> form) {
        Map<String, Object> vars = new LinkedHashMap<>();

        for (var entry : form.entrySet()) {
            String key = entry.getKey();
            if ("processInstanceId".equals(key)) continue;
            vars.put(key, entry.getValue());
        }

        taskService.complete(taskId, vars);
        return "redirect:/app/task?processInstanceId=" + processInstanceId;
    }

    // Reset is handled via the JSON controller (/program/workflow/*) so it shows in Network tab.
}

