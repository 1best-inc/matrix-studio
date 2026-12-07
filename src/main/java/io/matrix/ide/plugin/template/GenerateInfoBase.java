package io.matrix.ide.plugin.template;

import com.intellij.ide.fileTemplates.FileTemplateManager;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.roots.JavaProjectRootsUtil;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.PsiDirectory;
import com.intellij.psi.PsiManager;
import com.intellij.refactoring.PackageWrapper;
import com.intellij.refactoring.move.moveClassesOrPackages.AutocreatingSingleSourceRootMoveDestination;
import io.matrix.avro.Schema;
import io.matrix.idl.parser.MdModelParser;
import io.matrix.model.*;
import io.matrix.model.element.MdField;
import io.matrix.model.element.MdMethod;
import io.matrix.model.file.MdDomainObject;
import io.matrix.model.file.MdFile;
import io.matrix.model.filter.CommonFilters;
import io.matrix.model.filter.ElementFilter;
import io.matrix.model.filter.FilterContext;
import io.matrix.model.filter.MetadataFinder;
import lombok.Data;

import java.util.*;

@Data
public abstract class GenerateInfoBase<M extends Metadata> {
    protected MdBlueprint blueprint;
    protected final M metadata;
    protected Project project;
    protected PsiDirectory directory;
    protected Map<String, Object> propMap;
    protected boolean isReformat = true;
    protected Set<String> importSet;
    protected Map<String, Object> contextMap;

    protected GenerateInfoBase(Project project, M metadata, PsiDirectory directory) {
        this.metadata = metadata;
        this.project = project;
        this.directory = directory;
        this.init();
    }

    public Set<String> getImports() {
        return importSet;
    }

    private void init() {
        propMap = new HashMap<>();
        propMap.put("project", project);
        propMap.put("meta", metadata);
        propMap.put("propMap", propMap);
        propMap.put("TemplateUtil", GenerateByTemplateUtil.class);
        propMap.put("StrExt", StringExt.class);
        propMap.put("ContextUtil", new ContextUtil());
        propMap.put("FindUtil", new FindUtil());
        propMap.put("ImportUtil", new ImportUtil());

        Properties properties = FileTemplateManager.getInstance(project).getDefaultProperties();
        properties.forEach((k, v) -> propMap.put(k.toString(), v));
        if (metadata instanceof MdFile mdFile) {
            propMap.put("PACKAGE_NAME", mdFile.getNamespace());
            propMap.put("NAME", mdFile.getName());
        }
        MdExtInfo extInfo = metadata.getExt();
        if (extInfo != null && extInfo.getAttributes() != null) {
            propMap.putAll(extInfo.getAttributes());
        }
        if (metadata instanceof MdFile mdFile) {
            addProp("file", mdFile);
        }
        this.init(metadata);
    }

    public void addProp(String key, Object value) {
        propMap.put(key, value);
    }

    public abstract String getTemplateText();

    protected abstract void init(M metadata);

    protected boolean matchSourceRoot(VirtualFile sourceRoot) {
        return true;
    }

    public PsiDirectory getDirectory() {
        if (directory != null) {
            return directory;
        }
        if (metadata instanceof MdFile mdFile) {
            VirtualFile targetSourceRoot = getTargetSourceRoot();
            directory = getTargetDirectory(project, targetSourceRoot, mdFile.getNamespace());
            return directory;
        }
        return null;
    }

    public VirtualFile getTargetSourceRoot() {
        final List<VirtualFile> sourceRoots = JavaProjectRootsUtil.getSuitableDestinationSourceRoots(project);
        return sourceRoots.stream().filter(this::matchSourceRoot).findFirst().orElse(null);
    }

    public static PsiDirectory getTargetDirectory(Project project, VirtualFile sourceRoot, String packageName) {
        if (sourceRoot == null) {
            return null;
        }
        final PsiManager psiManager = PsiManager.getInstance(project);
        final PackageWrapper packageWrapper = new PackageWrapper(psiManager, packageName);
        return new AutocreatingSingleSourceRootMoveDestination(packageWrapper, sourceRoot).getTargetDirectory((PsiDirectory) null);
    }

    public static GenerateInfoBase getGenerateInfo(Project project, MdFile mdFile, MdMethod mdMethod, boolean isInterface) {
        GenerateInfoBase info = null;
        if (mdMethod != null) {
            StringBuilder sb = new StringBuilder();
            sb.append("public ${meta.returnType} ${meta.name}(#foreach($input in $meta.inputs)${input.typePresentableText} ${input.name} #if($foreach.hasNext),#end #end)");
            if (isInterface) {
                sb.append(";");
            } else {
                sb.append("{");
                sb.append("}");
            }
            info = new CustomGenerateInfo(project, mdMethod, sb.toString());
        } else {
            info = new BuildInGenerateInfo(project, mdMethod, null, "Matrix Method");
        }
        info.addProp("file", mdFile);
        return info;
    }

    public static GenerateInfoBase getGenerateInfo(Project project, MdFile mdFile, MdField mdField) {
        return new BuildInGenerateInfo(project, mdField, null, "Matrix Field");
    }

    public class ImportUtil {
        ImportUtil() {
            importSet = new HashSet<>();
        }

        public void add(String className) {
            importSet.add(className);
        }

        public void addFromBlueprint(String simpleName) {
            Map<String, Schema> schemaMap = MdModelParser.getSchemaMap(blueprint);
            if (schemaMap == null) {
                return;
            }
            Schema schema = schemaMap.get(simpleName);
            if (schema != null) {
                add(schema.getFullName());
            }
        }

        public String generate() {
            StringBuilder sb = new StringBuilder();
            importSet.forEach(s -> sb.append("import ").append(s).append(";\n"));
            return sb.toString();
        }
    }

    public <T> T getCtxProperty(String key) {
        return (T) contextMap.get(key);
    }

    public <T> void setCtxProperty(String key, T value) {
        contextMap.put(key, value);
    }

    public class ContextUtil {
        ContextUtil() {
            contextMap = new HashMap<>();
        }

        public <T> T get(String key) {
            return getCtxProperty(key);
        }

        public <T> void put(String key, T value) {
            setCtxProperty(key, value);
        }
    }

    public class FindUtil {

        public MdDomainObject findAggregateRoot() {
            Metadata meta = blueprint != null ? blueprint : metadata;
            return MetadataFinder.findFirst(meta, MdKind.DOMAIN_OBJECT, CommonFilters.byAggregateRoot());
        }

        public List<? extends Metadata> findAllEntity() {
            Metadata meta = blueprint != null ? blueprint : metadata;
            return MetadataFinder.findAll(meta, MdKind.DOMAIN_OBJECT, CommonFilters.byAggregateRootOrEntity());
        }

        public List<? extends Metadata> findField(MdFile mdFile, boolean excludeList, boolean excludeMap, boolean excludeValueObject, boolean excludeEntity) {
            // 根据排除选项创建过滤器
            List<ElementFilter<FilterContext>> excludeFilters = new ArrayList<>();
            
            if (excludeList) {
                excludeFilters.add(CommonFilters.byListField());
            }
            if (excludeMap) {
                excludeFilters.add(CommonFilters.byMapField());
            }
            if (excludeValueObject) {
                excludeFilters.add(CommonFilters.byDomainTypeField("VALUE_OBJECT"));
            }
            if (excludeEntity) {
                excludeFilters.add(CommonFilters.byEntityField());
            }
            
            // 构建最终过滤器
            ElementFilter<FilterContext> filter;
            if (excludeFilters.isEmpty()) {
                // 没有排除条件，返回所有字段
                filter = CommonFilters.all();
            } else {
                // 排除指定类型的字段：NOT (A OR B OR C) = NOT A AND NOT B AND NOT C
                ElementFilter<FilterContext> excludeAny = CommonFilters.anyOf(excludeFilters.toArray(new ElementFilter[0]));
                filter = ctx -> !excludeAny.test(ctx);
            }
            
            // 直接在传入的MdFile中查找字段
            return MetadataFinder.findAll(mdFile, MdKind.FIELD, filter);
        }
    }
}
