package com.process.api.vo;

public enum TaskType {
    USER_TASK("userTask");

    private final String key;

    TaskType(String key) {
        this.key = key;
    }

    public String getKey() {
        return key;
    }

    public static TaskType fromKey(String key) {
        for (TaskType t : values()) {
            if (t.key.equals(key)) return t;
        }
        throw new IllegalArgumentException("Unknown task type key: " + key);
    }
}

