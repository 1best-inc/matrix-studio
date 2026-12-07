package io.matrix.ide.plugin.domain.codegen.template;

import io.matrix.codegen.template.EvalByVelocity;
import org.apache.velocity.app.VelocityEngine;
import org.apache.velocity.runtime.RuntimeConstants;

import java.util.Properties;

/**
 * IDEA环境下的Velocity模版引擎实现
 * 复用IDEA环境自带的Velocity依赖，避免引入额外的velocity-engine-core依赖
 */
public class EvalByIntelliJ extends EvalByVelocity {

    @Override
    public String name() {
        return "idea";
    }

    @Override
    protected VelocityEngine createVelocityEngine() {
        Properties p = new Properties();
        // 在IDEA环境下，通常不需要复杂的ResourceLoader，因为我们主要使用evaluate(String)
        // 但为了兼容性，可以配置一个空的或默认的配置
        p.setProperty(RuntimeConstants.INPUT_ENCODING, "UTF-8");

        VelocityEngine ve = new VelocityEngine();
        try {
            ve.init(p);
        } catch (Exception e) {
            // 忽略初始化错误，尝试使用默认配置
            ve.init();
        }
        return ve;
    }
}
