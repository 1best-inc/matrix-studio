package io.matrix.llm.runtime;

import dev.langchain4j.rag.query.Query;
import dev.langchain4j.rag.query.transformer.QueryTransformer;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class QuoteQueryTransformer implements QueryTransformer {
    private final Pattern pattern;

    public QuoteQueryTransformer() {
        this("[“\"'](.*?)[”\"']");
    }

    public QuoteQueryTransformer(String pattern) {
        this.pattern = Pattern.compile(pattern);
    }

    @Override
    public List<Query> transform(Query originalQuery) {
        String text = originalQuery.text();
        Matcher matcher = pattern.matcher(text);
        if (matcher.find()) {
            String extracted = matcher.group(1);
            return List.of(Query.from(extracted));
        }
        // 否则提取括号内内容
        Pattern parenPattern = Pattern.compile("\\((.*?)\\)");
        Matcher parenMatcher = parenPattern.matcher(text);
        if (parenMatcher.find()) {
            String extracted = parenMatcher.group(1);
            return List.of(Query.from(extracted));
        }
        // 默认返回原查询
        return List.of(originalQuery);
    }
}
