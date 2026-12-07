package io.matrix.plugin.domain.metadata.model;

public enum ReportMetaStatusType {
    REQ_RECIVED("req_recived", "上传请求已收到"),
    REQ_SAVED("req_saved", "请求json已上传保存"),
    MSG_SEND("msg_sent", "异步处理消息已发送"),
    REQ_RETURNED("req_returned", "已返回给插件 记录表id"),
    REQ_PROCESSING("req_processing", "请求处理中"),
    REQ_SUCC("req_successed", "元数据上报成功！"),
    REQ_SAVE_FIELD("req_saved_failed", "请求json上传保存失败"),
    REQ_SAVE_FIELD_RETURN("req_saved_failed_returned", "已返回给插件请求json上传保存失败信息"),
    MSG_SEND_FIELD("msg_sent_failed", "异步处理消息发送失败"),
    MSG_SEND_FIELD_RETURNED("msg_sent_failed_returned", "已返回给插件异步处理消息发送失败信息"),
    RESP_SAVE_FIELD("resp_saved_failed", "返回错误信息上传失败"),
    REQ_FIELD("req_failed", "请求处理失败(errorMsg 才有值)"),
    REQ_TIME_OUT("req_time_out", "元数据上报超时！");

    private final String code;
    private String desc;

    ReportMetaStatusType(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public final String getCode() {
        return this.code;
    }

    public final String getDesc() {
        return this.desc;
    }

    public static ReportMetaStatusType fromCode(String code) {
        for (ReportMetaStatusType status : values()) {
            if (status.getCode().equalsIgnoreCase(code)) {
                return status;
            }
        }
        return null;
    }
}
