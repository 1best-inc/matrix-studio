package io.matrix.ide.plugin.domain.config;

import com.intellij.openapi.components.Service;
import io.matrix.plugin.domain.config.GlobalConfigManagerImpl;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
@Service(Service.Level.PROJECT)
public final class GlobalConfigService extends GlobalConfigManagerImpl {
}
