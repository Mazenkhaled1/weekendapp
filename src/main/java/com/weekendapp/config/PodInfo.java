package com.weekendapp.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Holds the identity of the pod running this instance.
 * Resolution order: POD_NAME env var (set via the k8s downward API) -> HOSTNAME env var
 * (k8s sets this to the pod name by default) -> "unknown-pod".
 */
@Component
public class PodInfo {

    private final String podId;

    public PodInfo(@Value("${POD_NAME:${HOSTNAME:unknown-pod}}") String podId) {
        this.podId = podId;
    }

    public String getPodId() {
        return podId;
    }
}
