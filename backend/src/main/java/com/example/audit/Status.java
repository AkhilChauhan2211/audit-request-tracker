package com.example.audit;
public enum Status {
    PENDING, IN_PROGRESS, COMPLETED, FAILED;

    public boolean canMoveTo(Status next) {
        return switch (this) {
            case PENDING -> next == IN_PROGRESS || next == FAILED;
            case IN_PROGRESS -> next == COMPLETED;
            case COMPLETED, FAILED -> false;
        };
    }
}
