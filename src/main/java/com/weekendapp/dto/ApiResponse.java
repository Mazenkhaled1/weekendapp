package com.weekendapp.dto;

/** Standard envelope: every response carries the id of the pod that served it. */
public record ApiResponse<T>(String podId, T data) {
}
