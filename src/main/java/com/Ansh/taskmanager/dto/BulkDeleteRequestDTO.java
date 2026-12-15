package com.Ansh.taskmanager.dto;

import java.util.List;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public class BulkDeleteRequestDTO {

    @NotEmpty(message = "Task IDs cannot be empty")
    private List<@NotNull(message = "Task ID cannot be null") Long> ids;

    public BulkDeleteRequestDTO() {
    }

    public List<Long> getIds() {
        return ids;
    }

    public void setIds(List<Long> ids) {
        this.ids = ids;
    }
}
