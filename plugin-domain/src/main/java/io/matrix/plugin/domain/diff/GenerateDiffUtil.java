package io.matrix.plugin.domain.diff;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import io.matrix.plugin.domain.diff.domain.*;
import io.matrix.plugin.domain.diff.schema.IDiffSchema;

import java.util.*;

public class GenerateDiffUtil {
    private static final Map<String, Integer> modelTypeOrderMap;

    static {
        modelTypeOrderMap = new HashMap<>();
        modelTypeOrderMap.put("domain-object", 1);
        modelTypeOrderMap.put("domain-service", 2);
        modelTypeOrderMap.put("structure-object", 3);
        modelTypeOrderMap.put("application-service", 4);
        modelTypeOrderMap.put("business-capability-api", 5);
        modelTypeOrderMap.put("data-object", 6);
    }

    public static IDiff generateDiff(IDiffSchema source, IDiffSchema target, boolean ignoreOrder) {
        List<IDiffSchema> sources = new ArrayList();
        List<IDiffSchema> targets = new ArrayList();
        if (source != null) {
            sources.add(source);
        }

        if (target != null) {
            targets.add(target);
        }

        return generateDiffList(sources, targets, ignoreOrder).get(0);
    }

    public static <T extends IDiffSchema> List<? extends IDiff> generateDiffList(List<T> sources, List<T> targets, boolean ignoreOrder) {
        Map<String, T> targetMap = new LinkedHashMap<>();
        targets.forEach(target -> targetMap.put(target.fetchNodeId(), target));
        List<ElementDiff> results = new ArrayList<>();
        List diffList;
        ElementDiff elementDiff;
        for (T source : sources) {
            String sourceId = source.fetchNodeId();
            if (sourceId == null) {
                continue;
            }
            T target = targetMap.remove(sourceId);
            if (target != null) {
                elementDiff = new ElementDiff();
                diffList = buildSourceTarget(source, target, ignoreOrder);
                elementDiff.setState(generateState(diffList));
                elementDiff.setCode(target.fetchNodeName());
                elementDiff.setType(target.fetchNodeType());
                elementDiff.setComment(buildComment(source.fetchCommentAttributes(), target.fetchCommentAttributes()));
                elementDiff.setChildren(diffList);
                results.add(elementDiff);
            } else {
                elementDiff = new ElementDiff();
                diffList = buildSource(source, ignoreOrder);
                elementDiff.setState("created");
                elementDiff.setCode(source.fetchNodeName());
                elementDiff.setType(source.fetchNodeType());
                elementDiff.setComment(buildComment(source.fetchCommentAttributes(), null));
                elementDiff.setChildren(diffList);
                results.add(elementDiff);
            }
        }

        for (T target : targetMap.values()) {
            elementDiff = new ElementDiff();
            diffList = buildTarget(target, ignoreOrder);
            elementDiff.setState("deleted");
            elementDiff.setCode(target.fetchNodeName());
            elementDiff.setType(target.fetchNodeType());
            elementDiff.setComment(buildComment(null, target.fetchCommentAttributes()));
            elementDiff.setChildren(diffList);
            results.add(elementDiff);
        }
        return results;
    }

    private static <T extends IDiffSchema> List<? extends IDiff> buildSource(T source, boolean ignoreOrder) {
        List<IDiff> result = new ArrayList();
        List<? extends IDiff> simpleDiffList = buildSimpleSourceTarget(source, null);
        result.addAll(simpleDiffList);
        Map<String, IDiffSchema> compositeAttributes = source.fetchCompositeAttributes();
        if (CollUtil.isNotEmpty(compositeAttributes)) {
            Iterator var5 = compositeAttributes.keySet().iterator();

            while(var5.hasNext()) {
                String key = (String)var5.next();
                IDiff diff = generateDiff((IDiffSchema)compositeAttributes.get(key), null, ignoreOrder);
                List<? extends IDiff> diffList = Arrays.asList(diff);
                ElementGroupDiff elementGroupDiff = new ElementGroupDiff();
                elementGroupDiff.setState(generateState(diffList));
                elementGroupDiff.setType(key);
                elementGroupDiff.setChildren(diffList);
                result.add(elementGroupDiff);
            }
        }

        Map<String, List<IDiffSchema>> compositeListAttributes = source.fetchCompositeListAttributes();
        if (CollUtil.isNotEmpty(compositeListAttributes)) {
            List<String> keySet = new ArrayList(compositeListAttributes.keySet());
            keySet.sort((left, right) -> {
                Integer lVal = (Integer)modelTypeOrderMap.getOrDefault(left, Integer.MAX_VALUE);
                Integer rVal = (Integer)modelTypeOrderMap.getOrDefault(right, Integer.MAX_VALUE);
                return lVal.compareTo(rVal);
            });
            Iterator var13 = keySet.iterator();

            while(var13.hasNext()) {
                String key = (String)var13.next();
                List<? extends IDiff> diffList = generateDiffList(compositeListAttributes.get(key), null, ignoreOrder);
                ElementGroupDiff elementGroupDiff = new ElementGroupDiff();
                elementGroupDiff.setState(generateState(diffList));
                elementGroupDiff.setType(key);
                elementGroupDiff.setChildren(diffList);
                result.add(elementGroupDiff);
            }
        }

        return result;
    }

    private static <T extends IDiffSchema> List<? extends IDiff> buildSourceTarget(T source, T target, boolean ignoreOrder) {
        List<IDiff> result = new ArrayList();
        List<? extends IDiff> simpleDiffList = buildSimpleSourceTarget(source, target);
        result.addAll(simpleDiffList);
        Set<String> compositeAttributes = new LinkedHashSet();
        Map<String, IDiffSchema> sCompositeAttributes = source.fetchCompositeAttributes();
        Map<String, IDiffSchema> tCompositeAttributes = target.fetchCompositeAttributes();
        if (CollUtil.isNotEmpty(sCompositeAttributes)) {
            compositeAttributes.addAll(sCompositeAttributes.keySet());
        }

        if (CollUtil.isNotEmpty(tCompositeAttributes)) {
            compositeAttributes.addAll(tCompositeAttributes.keySet());
        }

        Iterator var8 = compositeAttributes.iterator();

        while(var8.hasNext()) {
            String key = (String)var8.next();
            IDiff diff = generateDiff((IDiffSchema)sCompositeAttributes.get(key), (IDiffSchema)tCompositeAttributes.get(key), ignoreOrder);
            List<? extends IDiff> diffList = Arrays.asList(diff);
            ElementGroupDiff elementGroupDiff = new ElementGroupDiff();
            elementGroupDiff.setState(generateState(diffList));
            elementGroupDiff.setType(key);
            elementGroupDiff.setChildren(diffList);
            result.add(elementGroupDiff);
        }

        Set<String> compositeListAttributes = new LinkedHashSet();
        Map<String, List<IDiffSchema>> sCompositeListAttributes = source.fetchCompositeListAttributes();
        Map<String, List<IDiffSchema>> tCompositeListAttributes = target.fetchCompositeListAttributes();
        if (CollUtil.isNotEmpty(sCompositeListAttributes)) {
            compositeListAttributes.addAll(sCompositeListAttributes.keySet());
        }

        if (CollUtil.isNotEmpty(tCompositeListAttributes)) {
            compositeListAttributes.addAll(tCompositeListAttributes.keySet());
        }

        List<String> keySet = new ArrayList(compositeListAttributes);
        keySet.sort((left, right) -> {
            Integer lVal = (Integer)modelTypeOrderMap.getOrDefault(left, Integer.MAX_VALUE);
            Integer rVal = (Integer)modelTypeOrderMap.getOrDefault(right, Integer.MAX_VALUE);
            return lVal.compareTo(rVal);
        });
        Iterator var22 = keySet.iterator();

        while(var22.hasNext()) {
            String key = (String)var22.next();
            List<IDiffSchema> sourceList = sCompositeListAttributes != null ? sCompositeListAttributes.get(key) : null;
            List<IDiffSchema> targetList = tCompositeListAttributes != null ? tCompositeListAttributes.get(key) : null;
            List<? extends IDiff> diffList = generateDiffList(sourceList, targetList, ignoreOrder);
            ElementGroupDiff elementGroupDiff = new ElementGroupDiff();
            elementGroupDiff.setState(generateState(diffList));
            elementGroupDiff.setType(key);
            elementGroupDiff.setChildren(diffList);
            result.add(elementGroupDiff);
        }

        return result;
    }

    private static <T extends IDiffSchema> List<? extends IDiff> buildTarget(IDiffSchema target, boolean ignoreOrder) {
        List<IDiff> result = new ArrayList();
        List<AttributeDiff> simpleDiffList = buildSimpleSourceTarget(null, target);
        result.addAll(simpleDiffList);
        Map<String, IDiffSchema> compositeAttributes = target.fetchCompositeAttributes();
        if (CollUtil.isNotEmpty(compositeAttributes)) {
            for(String key : compositeAttributes.keySet()) {
                IDiff diff = generateDiff(null, compositeAttributes.get(key), ignoreOrder);
                List<IDiff> diffList = Arrays.asList(diff);
                ElementGroupDiff elementGroupDiff = new ElementGroupDiff();
                elementGroupDiff.setState(generateState(diffList));
                elementGroupDiff.setType(key);
                elementGroupDiff.setChildren(diffList);
                result.add(elementGroupDiff);
            }
        }

        Map<String, List<IDiffSchema>> compositeListAttributes = target.fetchCompositeListAttributes();
        if (CollUtil.isNotEmpty(compositeListAttributes)) {
            List<String> keySet = new ArrayList(compositeListAttributes.keySet());
            keySet.sort((left, right) -> {
                Integer lVal = modelTypeOrderMap.getOrDefault(left, Integer.MAX_VALUE);
                Integer rVal = modelTypeOrderMap.getOrDefault(right, Integer.MAX_VALUE);
                return lVal.compareTo(rVal);
            });

            for(String key : keySet) {
                List<? extends IDiff> diffList = generateDiffList(null, compositeListAttributes.get(key), ignoreOrder);
                ElementGroupDiff elementGroupDiff = new ElementGroupDiff();
                elementGroupDiff.setState(generateState(diffList));
                elementGroupDiff.setType(key);
                elementGroupDiff.setChildren(diffList);
                result.add(elementGroupDiff);
            }
        }
        return result;
    }

    public static String generateState(List<? extends IDiff> diffList) {
        Set<String> stateSet = new HashSet();
        if (CollUtil.isNotEmpty(diffList)) {
            diffList.forEach((diff) -> {
                stateSet.add(diff.getState());
            });
        }
        if (stateSet.size() > 1) {
            return "modified";
        } else {
            return stateSet.size() == 1 ? stateSet.iterator().next() : "none";
        }
    }

    private static List<AttributeDiff> buildSimpleSourceTarget(IDiffSchema source, IDiffSchema target) {
        Map<String, Object> sourceMap = source != null ? source.fetchSimpleAttributes() : null;
        Map<String, Object> targetMap = target != null ? target.fetchSimpleAttributes() : null;
        Set<String> keys = new LinkedHashSet();
        Optional<Map> sourceMapOpt = Optional.ofNullable(sourceMap);
        Optional<Map> targetMapOpt = Optional.ofNullable(targetMap);
        if (sourceMapOpt.isPresent()) {
            keys.addAll(sourceMap.keySet());
        }
        if (targetMapOpt.isPresent()) {
            keys.addAll(targetMap.keySet());
        }
        List<AttributeDiff> result = new ArrayList();
        for (String key : keys) {
            Object sourceValue = sourceMapOpt.map((map) -> map.get(key)).orElse(null);
            Object targetValue = targetMapOpt.map((map) -> map.get(key)).orElse(null);
            AttributeDiff attributeDiff = new AttributeDiff();
            attributeDiff.setBefore(targetValue);
            attributeDiff.setAfter(sourceValue);
            attributeDiff.setType("item");
            if (targetMapOpt.isEmpty()) {
                attributeDiff.setState("created");
            } else if (sourceMapOpt.isEmpty()) {
                attributeDiff.setState("deleted");
            } else {
                boolean objEqual = Objects.equals(sourceValue, targetValue);
                boolean eqRs = objEqual || allEmptySting(sourceValue, targetValue);
                attributeDiff.setState(eqRs ? "none" : "modified");
            }
            attributeDiff.setCode(key);
            result.add(attributeDiff);
        }
        return result;
    }

    private static boolean allEmptySting(Object object1, Object object2) {
        return mayBeEmptyString(object1) && mayBeEmptyString(object2);
    }

    private static boolean mayBeEmptyString(Object object) {
        return object == null || object instanceof String && StrUtil.isEmpty((String) object);
    }

    private static Map<String, DiffValue> buildComment(Map<String, Object> source, Map<String, Object> target) {
        Set<String> keys = new LinkedHashSet();
        Optional<Map> sourceOpt = Optional.ofNullable(source);
        Optional<Map> targetOpt = Optional.ofNullable(target);
        if (sourceOpt.isPresent()) {
            keys.addAll(source.keySet());
        }

        if (targetOpt.isPresent()) {
            keys.addAll(target.keySet());
        }
        if (CollUtil.isEmpty(keys)) {
            return null;
        }
        Map<String, DiffValue> result = new LinkedHashMap();
        for (String key : keys) {
            Object sourceValue = sourceOpt.map((map) -> map.get(key)).orElse(null);
            Object targetValue = targetOpt.map((map) -> map.get(key)).orElse(null);
            DiffValue diffValue = new DiffValue();
            diffValue.setBefore(targetValue);
            diffValue.setAfter(sourceValue);
            result.put(key, diffValue);
        }
        return result;
    }
}
