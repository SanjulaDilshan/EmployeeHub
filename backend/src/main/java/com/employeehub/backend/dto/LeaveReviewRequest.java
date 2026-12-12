package com.employeehub.backend.dto;

import jakarta.validation.constraints.Size;

public class LeaveReviewRequest {

    @Size(max = 500, message = "Review comment cannot exceed 500 characters")
    private String comment;

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}
