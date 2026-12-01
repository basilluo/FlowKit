package com.basil.flow.mq.constants;

/**
 * @Author luole
 * description:
 */
public class WorkflowMqConstants {

    public static final String TOPIC = "flowEngineWorkflow";

    public static class Tags {
        public static final String WORKFLOW_START_TAG = "workflowStart";
        public static final String WORKFLOW_END_TAG = "workflowEnd";
        public static final String WORKFLOW_REJECT_TAG = "workflowReject";
        public static final String WORKFLOW_SEND_OA_EVENT_TAG = "workflowSendOaEvent";


    }
}
