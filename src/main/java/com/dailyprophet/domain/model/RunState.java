package com.dailyprophet.domain.model;

public enum RunState {
    PENDING,
    PLANNING,
    EXECUTING,
    EVALUATING,
    RETRYING,
    COMPLETED,
    FAILED,
    ABORTED
}
