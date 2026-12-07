package io.matrix.ide.plugin.util;

import com.intellij.openapi.Disposable;
import com.intellij.openapi.application.Application;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.command.CommandProcessor;
import com.intellij.openapi.command.WriteCommandAction;
import com.intellij.openapi.progress.PerformInBackgroundOption;
import com.intellij.openapi.progress.ProgressIndicator;
import com.intellij.openapi.progress.ProgressManager;
import com.intellij.openapi.progress.Task;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.startup.StartupManager;
import com.intellij.openapi.util.Computable;
import com.intellij.openapi.util.EmptyRunnable;
import com.intellij.openapi.util.NlsContexts;
import com.intellij.util.SequentialModalProgressTask;
import com.intellij.util.SequentialTask;
import com.intellij.util.concurrency.AppExecutorUtil;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

public final class ThreadUtil {
    public static final ThreadUtil INSTANCE = new ThreadUtil();

    private Application getApplication() {
        return ApplicationManager.getApplication();
    }

    public static void runAfterProjectOpened(@NotNull Project project, @NotNull Runnable runnable) {
        Intrinsics.checkNotNullParameter(project, "project");
        Intrinsics.checkNotNullParameter(runnable, "runnable");
        if (!project.isDisposed()) {
            StartupManager.getInstance(project).runAfterOpened(runnable);
        }
    }

    public static boolean isOnEDT() {
        return INSTANCE.getApplication().isDispatchThread();
    }

    public static void runOnEDT(@NotNull Runnable runnable) {
        Intrinsics.checkNotNullParameter(runnable, "runnable");
        invokeLater(runnable);
    }

    public static <T> T writeOnEDT(@NotNull Supplier<? extends T> supplier) {
        Intrinsics.checkNotNullParameter(supplier, "supplier");
        return runWriteActionOnEDT(supplier);
    }

    public static <T> CompletableFuture<T> writeOnEDTwF(@NotNull Supplier<T> action) {
        Intrinsics.checkNotNullParameter(action, "action");
        return invokeLaterF(action);
    }

    public static <T> T runWriteActionOnEDT(@NotNull Supplier<? extends T> supplier) {
        Intrinsics.checkNotNullParameter(supplier, "supplier");
        return invokeLaterF(supplier).join();
    }

    public static <T> CompletableFuture<T> invokeLaterF(@NotNull Supplier<T> supplier) {
        Application app = INSTANCE.getApplication();
        CompletableFuture<T> future = new CompletableFuture<T>();
        if (!app.isDispatchThread() && !app.isUnitTestMode()) {
            app.invokeLater(() -> {
                complete(future, supplier);
            });
        } else {
            complete(future, supplier);
        }
        return future;
    }

    public static <T> void complete(@NotNull CompletableFuture<T> feature, @NotNull Supplier<T> supplier) {
        try {
            T rs = supplier.get();
            feature.complete(rs);
        } catch (Throwable e) {
            feature.completeExceptionally(e);
        }
    }

    public static void invokeLater(@NotNull Disposable disposable, @NotNull Runnable task) {

    }

    public static void invokeLater(@NotNull Runnable runnable) {
        Application app = INSTANCE.getApplication();
        if (app.isDispatchThread() || app.isUnitTestMode()) {
            runnable.run();
        } else {
            app.invokeLater(runnable);
        }
    }

    public static ExecutorService getAppExecutorService() {
        Intrinsics.checkNotNullExpressionValue(AppExecutorUtil.getAppExecutorService(), "getAppExecutorService(...)");
        return AppExecutorUtil.getAppExecutorService();
    }

    public static <T> CompletableFuture<T> executeOnNotEDT(boolean handleError, boolean throwAfterHandleError, @NotNull Supplier<? extends T> supplier) {
        Intrinsics.checkNotNullParameter(supplier, "supplier");
        CompletableFuture<?> completableFuture = CompletableFuture.supplyAsync(supplier::get, getAppExecutorService());
        Intrinsics.checkNotNull(completableFuture);
        Intrinsics.checkNotNullExpressionValue(INSTANCE.handleFuture(handleError, throwAfterHandleError, completableFuture), "handleFuture(...)");
        return (CompletableFuture) INSTANCE.handleFuture(handleError, throwAfterHandleError, completableFuture);
    }

    private <T> CompletableFuture<T> handleFuture(boolean handleError, boolean throwAfterHandleError, CompletableFuture<T> completedFuture) {
        return handleError ?
                completedFuture.exceptionally(e -> handleFuture(throwAfterHandleError, e)) :
                completedFuture;
    }

    private static <T> T handleFuture(boolean throwAfterHandleError, Throwable e) {
        Intrinsics.checkNotNull(e);
        if (throwAfterHandleError)
            throw new RuntimeException(e);
        return null;
    }

    public static <T> CompletableFuture<T> executeOnPooledThread(boolean handleError, boolean throwAfterHandleError, @NotNull Supplier<T> action) {
        Intrinsics.checkNotNullParameter(action, "action");
        CompletableFuture<?> completableFuture = CompletableFuture.supplyAsync(action, getAppExecutorService());
        Intrinsics.checkNotNull(completableFuture);
        Intrinsics.checkNotNullExpressionValue(INSTANCE.handleFuture(handleError, throwAfterHandleError, completableFuture), "handleFuture(...)");
        return (CompletableFuture) INSTANCE.handleFuture(handleError, throwAfterHandleError, completableFuture);
    }

    public static <T> T read(Supplier<T> supplier) {
        Computable<T> computation = () -> supplier.get();
        return INSTANCE.getApplication().runReadAction(computation);
    }

    public static void runProgressTask(Project project, Map<String, Runnable> preparations) {
        ProgressManager.getInstance().run(new ProgressTask(project, "Progress", preparations));
    }

    /**
     * Executes a list of task stages. Each stage is supplied dynamically and executed in parallel (multi-threaded).
     * The next stage begins only after all tasks in the current stage have completed.
     *
     * @param project    The project context.
     * @param title      The title of the background task.
     * @param taskStages A list of suppliers, where each supplier provides a list of Runnables for a stage.
     */
    public static void runStageTasks(Project project, String title, List<Supplier<List<Runnable>>> taskStages) {
        Intrinsics.checkNotNullParameter(project, "project");
        Intrinsics.checkNotNullParameter(title, "title");
        Intrinsics.checkNotNullParameter(taskStages, "taskStages");

        ProgressManager.getInstance().run(new Task.Backgroundable(project, title, true) {
            @Override
            public void run(@NotNull ProgressIndicator indicator) {
                int totalStages = taskStages.size();
                for (int i = 0; i < totalStages; i++) {
                    if (indicator.isCanceled()) break;

                    indicator.setText("Executing stage " + (i + 1) + "/" + totalStages);
                    indicator.setFraction((double) i / totalStages);

                    // Get tasks for the current stage
                    List<Runnable> tasks = taskStages.get(i).get();
                    if (tasks == null || tasks.isEmpty()) continue;

                    // Execute tasks in parallel
                    List<CompletableFuture<Void>> futures = new ArrayList<>();
                    AtomicInteger completedCount = new AtomicInteger(0);
                    int totalTasks = tasks.size();

                    for (Runnable task : tasks) {
                        if (indicator.isCanceled()) break;
                        int finalI = i;
                        futures.add(CompletableFuture.runAsync(() -> {
                            if (!indicator.isCanceled()) {
                                try {
                                    // Wrap the task execution in a write action if it modifies files
                                    ApplicationManager.getApplication().invokeAndWait(() -> {
                                        ApplicationManager.getApplication().runWriteAction(task);
                                    });
                                } finally {
                                    int completed = completedCount.incrementAndGet();
                                    indicator.setText2("Stage " + (finalI + 1) + ": " + completed + "/" + totalTasks);
                                }
                            }
                        }, AppExecutorUtil.getAppExecutorService()));
                    }

                    // Wait for all tasks in this stage to complete
                    if (!futures.isEmpty()) {
                        try {
                            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
                        } catch (Exception e) {
                            throw new RuntimeException("Stage " + (i + 1) + " execution failed", e);
                        }
                    }
                }
            }
        });
    }

    final static class ProgressTask extends Task.ConditionalModal {
        private final Map<String, Runnable> preparations = new LinkedHashMap<>();
        private final Map<String, Runnable> taskMap;

        public ProgressTask(@Nullable Project project, @NlsContexts.ProgressTitle @NotNull String title, Map<String, Runnable> taskMap) {
            super(project, title, true, PerformInBackgroundOption.ALWAYS_BACKGROUND);
            this.taskMap = taskMap;
        }

        @Override
        public void run(@NotNull ProgressIndicator indicator) {
            for (Map.Entry<String, Runnable> entry : taskMap.entrySet()) {
                if (indicator.isCanceled()) {
                    break;
                }
                Runnable runnable = entry.getValue();
                if (runnable == null || runnable == EmptyRunnable.INSTANCE) {
                    continue;
                }
                preparations.put(entry.getKey(), runnable);
            }
        }

        @Override
        public void onSuccess() {
            if (!preparations.isEmpty()) {
                final SequentialModalProgressTask
                        progressTask = new SequentialModalProgressTask(myProject, getTitle(), true);
                progressTask.setMinIterationTime(200);
                progressTask.setTask(new ProgressSequentialTask(preparations, progressTask));
                WriteCommandAction.writeCommandAction(myProject)
                        .withName(getTitle())
                        .run(() -> {
                            CommandProcessor.getInstance().markCurrentCommandAsGlobal(myProject);
                            ProgressManager.getInstance().run(progressTask);
                        });
            }
        }
    }

    final static class ProgressSequentialTask implements SequentialTask {
        private final int mySize;
        private final Iterator<Runnable> myRunnables;
        private final SequentialModalProgressTask myProgressTask;
        private int myIdx;

        private ProgressSequentialTask(Map<String, Runnable> runnables, SequentialModalProgressTask progressTask) {
            myRunnables = runnables.values().iterator();
            myProgressTask = progressTask;
            mySize = runnables.size();
        }

        @Override
        public boolean isDone() {
            return myIdx > mySize - 1;
        }

        @Override
        public boolean iteration() {
            final ProgressIndicator indicator = myProgressTask.getIndicator();
            if (indicator != null) {
                indicator.setFraction((double) myIdx / mySize);
            }
            myRunnables.next().run();
            myIdx++;
            return true;
        }

        @Override
        public void stop() {
            myIdx = mySize;
        }
    }
}
