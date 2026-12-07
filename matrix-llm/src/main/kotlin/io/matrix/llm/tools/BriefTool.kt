package io.matrix.llm.tools

import dev.langchain4j.agent.tool.P
import dev.langchain4j.agent.tool.Tool
import kotlinx.serialization.Serializable
import org.slf4j.LoggerFactory
import java.io.File
import java.time.Instant
import java.time.format.DateTimeFormatter

// 消息状态枚举
enum class MessageStatus {
    NORMAL, PROACTIVE
}

// 附件类
@Serializable
data class Attachment(
    @P("The file path of the attachment")
    val path: String,
    @P("The size of the file in bytes")
    val size: Long,
    @P("Whether the file is an image")
    val isImage: Boolean,
    @P("Optional UUID for the file")
    val file_uuid: String? = null
)

// 工具执行结果类
@Serializable
data class BriefResult(
    @P("The message sent to the user")
    val message: String,
    @P("Optional list of attachments")
    val attachments: List<Attachment>? = null,
    @P("The timestamp when the message was sent")
    val sentAt: String? = null
) : ToolReturn()

// 工具参数类
@Serializable
data class BriefParams(
    @P("The message to send to the user")
    val message: String,
    @P("Optional list of file paths to attach")
    val attachments: List<String>? = null,
    @P("The status of the message (normal or proactive)")
    val status: String = "normal"
) : ToolParams()

class BriefTool : ToolCommand<BriefParams, BriefResult>("brief") {
    private val log = LoggerFactory.getLogger(BriefTool::class.java)

    // 验证附件路径
    private fun validateAttachmentPaths(attachments: List<String>): ValidationResult {
        for (path in attachments) {
            val file = File(path)
            if (!file.exists()) {
                return ValidationResult(false, "Attachment file does not exist: $path")
            }
            if (!file.canRead()) {
                return ValidationResult(false, "Attachment file is not readable: $path")
            }
        }
        return ValidationResult(true)
    }

    // 解析附件
    private fun resolveAttachments(attachments: List<String>): List<Attachment> {
        return attachments.map { path ->
            val file = File(path)
            val size = file.length()
            val isImage = isImageFile(file)
            Attachment(path, size, isImage)
        }
    }

    // 检查文件是否是图片
    private fun isImageFile(file: File): Boolean {
        val imageExtensions = setOf(".jpg", ".jpeg", ".png", ".gif", ".webp", ".bmp")
        val extension = file.extension.lowercase()
        return imageExtensions.contains(".$extension")
    }

    // 验证结果类
    data class ValidationResult(
        val result: Boolean,
        val message: String? = null
    )

    // 发送消息的工具方法
    @Tool(
        name = "brief",
        value = ["Send a message to the user. Supports markdown formatting and file attachments."]
    )
    override fun execute(params: BriefParams): BriefResult {
        try {
            val message = params.message
            val attachments = params.attachments
            val status = params.status

            // 验证状态
            val messageStatus = when (status.lowercase()) {
                "proactive" -> MessageStatus.PROACTIVE
                "normal" -> MessageStatus.NORMAL
                else -> throw IllegalArgumentException("Invalid status. Must be 'normal' or 'proactive'")
            }

            // 验证附件
            if (attachments != null && attachments.isNotEmpty()) {
                val validationResult = validateAttachmentPaths(attachments)
                if (!validationResult.result) {
                    throw IllegalArgumentException(validationResult.message)
                }
            }

            // 记录事件
            log.info("Sending brief message: status={}, attachment_count={}", status, attachments?.size ?: 0)

            // 生成发送时间
            val sentAt = DateTimeFormatter.ISO_INSTANT.format(Instant.now())

            // 解析附件
            val resolvedAttachments = if (attachments != null && attachments.isNotEmpty()) {
                resolveAttachments(attachments)
            } else {
                null
            }

            // 返回结果
            return BriefResult(
                message = message,
                attachments = resolvedAttachments,
                sentAt = sentAt
            )
        } catch (e: Exception) {
            log.error("Error sending brief message: {}", e.message, e)
            throw RuntimeException("Error sending brief message: ${e.message}", e)
        }
    }
}