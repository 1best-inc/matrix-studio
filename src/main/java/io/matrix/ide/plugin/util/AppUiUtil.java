package io.matrix.ide.plugin.util;

import com.intellij.notification.*;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.progress.ProgressIndicator;
import com.intellij.openapi.progress.ProgressManager;
import com.intellij.openapi.progress.Task;
import com.intellij.openapi.project.Project;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

public final class AppUiUtil {

    public static void runBackgroundTask(@NotNull Project project, @NotNull String title, @NotNull Consumer<ProgressIndicator> task) {
        ProgressManager.getInstance().run(new Task.Backgroundable(project, title, true) {
            public void run(@NotNull ProgressIndicator indicator) {
                task.accept(indicator);
            }
        });
    }

    public static void runBackgroundTask(@NotNull Project project, @NotNull String title, @NotNull Runnable task) {
        runBackgroundTask(project, title, true, task);
    }

    public static void runBackgroundTask(@NotNull Project project, @NotNull String title, boolean canBeCancelled, @NotNull Runnable task) {
        ProgressManager.getInstance().run(new Task.Backgroundable(project, title, canBeCancelled) {
            public void run(@NotNull ProgressIndicator indicator) {
                task.run();
            }
        });
    }

    public static void sendNotification(Project project, String content) {
        sendNotification(project, content, NotificationType.INFORMATION);
    }

    public static void sendWarningNotification(Project project, String content) {
        sendNotification(project, content, NotificationType.WARNING);
    }

    public static void sendErrorNotification(Project project, String content) {
        sendNotification(project, content, NotificationType.ERROR);
    }

    private static void sendNotification(Project project, String content, NotificationType type) {
        // Ensure notifications are shown on the EDT
        ApplicationManager.getApplication().invokeLater(() -> {
            NotificationGroup notificationGroup =
                    NotificationGroupManager.getInstance().getNotificationGroup("io.matrix.idea.notifications");
            Notification notification = notificationGroup.createNotification(content, type);
            Notifications.Bus.notify(notification, project);
        });
    }
}
