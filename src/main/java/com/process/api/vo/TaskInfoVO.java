package com.process.api.vo;

public class TaskInfoVO {
    private final String name;
    private final String formKey;
    private final String taskDefinitionKey;
    private final TaskType taskType;

    public TaskInfoVO(String name, String formKey, String taskDefinitionKey, TaskType taskType) {
        this.name = name;
        this.formKey = formKey;
        this.taskDefinitionKey = taskDefinitionKey;
        this.taskType = taskType;
    }

    public String getName() {
        return name;
    }

    public String getFormKey() {
        return formKey;
    }

    public String getTaskDefinitionKey() {
        return taskDefinitionKey;
    }

    public TaskType getTaskType() {
        return taskType;
    }
}

