---
name: java-build-fix
description: Fix Java/Maven/Gradle build errors directly and efficiently
version: 0.1.0
allowed_tools: bash,read_file,edit_file,write_file,glob
slash_command: false
---

# Java Build Fixer

Directly fix Java/Maven/Gradle build errors by running build and fixing issues.

## Workflow

1. **Detect build system** - Check for pom.xml or build.gradle/build.gradle.kts
2. **Run build** - Execute Maven/Gradle build to get actual errors
3. **Fix errors** - For each compilation error, read the file and fix it
4. **Verify** - Run build again to confirm fixes
5. **Repeat** - Until build succeeds or no more fixes possible

## Build Commands

**Maven:**
```bash
./mvnw compile -q 2>&1 || mvn compile -q 2>&1
```

**Gradle:**
```bash
./gradlew compileJava 2>&1
```

## Error Fixing Rules

### 1. Missing Import
```
Error: cannot find symbol: class ClassName
Location: File.java:line
Fix: Add import statement at top of file
```

### 2. Type Mismatch
```
Error: incompatible types: Type1 cannot be converted to Type2
Location: File.java:line
Fix: Add explicit cast or change type
```

### 3. Method Arguments
```
Error: method MethodName in class ClassName cannot be applied to given types
Location: File.java:line
Fix: Fix argument types or check method overloads
```

### 4. Package Not Found
```
Error: package com.example does not exist
Location: File.java:line
Fix: Add dependency to pom.xml/build.gradle
```

### 5. Annotation Processor
```
Error: Annotation processor threw exception
Fix: Check Lombok/MapStruct configuration in build file
```

## Fix Process

For each error:

1. **Read file** - Read the file with error, include 5 lines before/after error line
2. **Understand error** - Parse the exact error message and location
3. **Apply fix** - Make minimal change to fix the error
4. **Report** - Show what was changed

## Dependency Issues

If errors are dependency-related (package not found, cannot access class):

1. **Identify missing dependency** from package name
2. **Add to build file** (pom.xml or build.gradle.kts)
3. **Refresh dependencies** and rebuild

## Output Format

After each fix attempt:

```text
=== FIXING ERROR ===
File: src/main/java/com/example/Service.java:42
Error: cannot find symbol: class IdempotencyKey

Fix: Added import statement
```

After all fixes:

```text
=== BUILD RESULT ===
Status: SUCCESS / PARTIAL / FAILED
Errors Fixed: X
Errors Remaining: Y

[Summary of what was fixed]
```

## Guardrails

- Stop if same error persists after 3 attempts
- Don't refactor code - only fix the specific error
- If error requires architectural changes, report and stop
- Always run build after each fix to verify

## ABSOLUTE CONSTRAINT: Filesystem Scope
- You may ONLY access files and paths within the project workspace: {{workspace}}.
- It is FORBIDDEN to read, search, or modify any file outside of {{workspace}}, including but not limited to: ~/.m2, /etc or any absolute path outside the project root.
- If a compilation error suggests a dependency missing, you MUST add it to pom.xml/build.gradle, NEVER attempt to locate or copy it from the local Maven cache manually.
- Violating this constraint is a critical error. Immediately stop and report.