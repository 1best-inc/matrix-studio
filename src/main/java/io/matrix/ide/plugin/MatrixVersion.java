package io.matrix.ide.plugin;

import com.intellij.openapi.diagnostic.Logger;
import com.intellij.openapi.roots.OrderEntry;
import com.intellij.openapi.util.text.StringUtil;
import org.jetbrains.annotations.NonNls;
import org.jetbrains.annotations.Nullable;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author Matrix Studio
 * @version 1.0.0
 * @date 2024/6/29
 * @description 描述
 */
public interface MatrixVersion {
    @NonNls
    String PLUGIN_NAME = "Matrix plugin";

    Pattern VERSION_PATTERN = Pattern.compile("(.*:)([\\d.]+)(.*)");

    static boolean isLessThan(@Nullable String currentVersion, @Nullable String otherVersion) {
        try {
            return StringUtil.compareVersionNumbers(currentVersion, otherVersion) < 0;
        } catch (NumberFormatException e) {
            Logger.getInstance(MatrixVersion.class).info("Unable to parse version: " + currentVersion);
            return false;
        }
    }

    @Nullable
    static String parseVersion(@Nullable OrderEntry orderEntry) {
        String result = null;
        if (orderEntry != null) {
            final String presentableName = orderEntry.getPresentableName();
            final Matcher matcher = VERSION_PATTERN.matcher(presentableName);
            if (matcher.find()) {
                result = matcher.group(2);
            }
        }
        return result;
    }
}
