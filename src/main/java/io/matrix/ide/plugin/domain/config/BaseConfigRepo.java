package io.matrix.ide.plugin.domain.config;

import com.intellij.openapi.components.PersistentStateComponent;
import com.intellij.openapi.components.Service;
import com.intellij.openapi.components.State;
import com.intellij.openapi.components.Storage;
import com.intellij.openapi.project.Project;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@State(name = "BaseConfig", storages = {@Storage(".matrix/MatrixProjectState.xml")})
@Service({Service.Level.PROJECT})
public final class BaseConfigRepo implements PersistentStateComponent<BaseConfig> {
    private final Project project;
    private volatile BaseConfig state;

    public BaseConfigRepo(@NotNull Project project) {
        this.project = project;
        this.state = new BaseConfig();
    }

    @NotNull
    public Project getProject() {
        return this.project;
    }

    @Override
    public @Nullable BaseConfig getState() {
        return state.copy();
    }

    @Override
    public void loadState(@NotNull BaseConfig state) {
        Intrinsics.checkNotNullParameter(state, "state");
        this.state = state.copy();
    }
}
