package io.matrix.ide.plugin.util;

import com.intellij.notification.*;
import io.matrix.ide.plugin.MatrixBundle;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class PluginUtil {
    public static final PluginUtil INSTANCE = new PluginUtil();

    private static final String TOOLS_MENU = "ToolsMenu";
    private static final String NORMAL_GROUP_ID = "BizWorks Normal";
    private static final String EMPTY_MSG = "empty message";
    private static final NotificationGroup NORMAL_GROUP = new NotificationGroup("Matrix Normal", NotificationDisplayType.BALLOON);

    public NotificationGroup getNORMAL_GROUP() {
        return NORMAL_GROUP;
    }

    private String defaultTitle() {
        return MatrixBundle.message("name");
    }

    public static void show(@Nullable String message, @NotNull NotificationType notificationType) {
        Intrinsics.checkNotNullParameter(notificationType, "notificationType");
        show(message, INSTANCE.defaultTitle(), notificationType, "ToolsMenu", null);
    }

    public static void show(@Nullable String message, @NotNull String title) {
        Intrinsics.checkNotNullParameter(title, "title");
        show(message, title, NotificationType.INFORMATION, "ToolsMenu", null);
    }

    public static void show(@Nullable String message, @NotNull String title, @NotNull NotificationType notificationType, @NotNull String groupDisplayId, @Nullable NotificationListener notificationListener) {
        Intrinsics.checkNotNullParameter(title, "title");
        Intrinsics.checkNotNullParameter(notificationType, "notificationType");
        Intrinsics.checkNotNullParameter(groupDisplayId, "groupDisplayId");
        Notification notification = new Notification(groupDisplayId, title, message, notificationType);
        if (notificationListener != null) {
            notification.setListener(notificationListener);
        }
        Notifications.Bus.notify(notification);
    }

    public static Notification create(@Nullable String message, @NotNull NotificationType notificationType) {
        Intrinsics.checkNotNullParameter(notificationType, "notificationType");
        return create(message, INSTANCE.defaultTitle(), notificationType, "ToolsMenu", null);
    }

    public static Notification create(@Nullable String message, @NotNull String title, @NotNull NotificationType notificationType, @NotNull String groupDisplayId, @Nullable NotificationListener notificationListener) {
        Intrinsics.checkNotNullParameter(title, "title");
        Intrinsics.checkNotNullParameter(notificationType, "notificationType");
        Intrinsics.checkNotNullParameter(groupDisplayId, "groupDisplayId");
        Notification notification = new Notification(groupDisplayId, title, message, notificationType);
        if (notificationListener != null) {
            notification.setListener(notificationListener);
        }
        return notification;
    }
}
