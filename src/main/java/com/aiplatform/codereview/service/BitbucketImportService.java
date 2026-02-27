package com.aiplatform.codereview.service;

import com.aiplatform.codereview.api.dto.BitbucketSubmissionRequest;
import com.aiplatform.codereview.common.NotFoundException;
import org.eclipse.jgit.api.CloneCommand;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.transport.UsernamePasswordCredentialsProvider;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.*;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

@Service
public class BitbucketImportService {

    public String loadJavaCode(BitbucketSubmissionRequest request) {
        Path tempDir = null;
        try {
            tempDir = Files.createTempDirectory("bb-repo-");

            CloneCommand clone = Git.cloneRepository()
                    .setURI(request.repoUrl())
                    .setDirectory(tempDir.toFile())
                    .setDepth(1);

            if (request.branch() != null && !request.branch().isBlank()) {
                clone.setBranch("refs/heads/" + request.branch().trim());
            }

            if (request.username() != null && !request.username().isBlank()
                    && request.appPassword() != null && !request.appPassword().isBlank()) {
                clone.setCredentialsProvider(new UsernamePasswordCredentialsProvider(
                        request.username().trim(),
                        request.appPassword().trim()
                ));
            }

            try (Git ignored = clone.call()) {
                Path sourceRoot = resolveSourceRoot(tempDir, request.subPath());
                String code = collectJavaFiles(sourceRoot);
                if (code.isBlank()) {
                    throw new NotFoundException("No .java files found in repository path");
                }
                return code;
            }
        } catch (Exception e) {
            throw new IllegalArgumentException("Failed to import Bitbucket repository: " + e.getMessage());
        } finally {
            if (tempDir != null) {
                deleteRecursively(tempDir);
            }
        }
    }

    private Path resolveSourceRoot(Path tempDir, String subPath) {
        if (subPath == null || subPath.isBlank()) {
            return tempDir;
        }
        Path resolved = tempDir.resolve(subPath).normalize();
        if (!resolved.startsWith(tempDir) || !Files.exists(resolved)) {
            throw new IllegalArgumentException("Invalid subPath: " + subPath);
        }
        return resolved;
    }

    private String collectJavaFiles(Path root) throws IOException {
        StringBuilder out = new StringBuilder();
        try (Stream<Path> stream = Files.walk(root)) {
            List<Path> javaFiles = stream
                    .filter(p -> Files.isRegularFile(p))
                    .filter(p -> p.toString().endsWith(".java"))
                    .limit(200)
                    .toList();

            for (Path file : javaFiles) {
                String content = Files.readString(file);
                out.append("// FILE: ").append(root.relativize(file)).append("\n");
                out.append(content).append("\n\n");
                if (out.length() > 500_000) {
                    break;
                }
            }
        }
        return out.toString();
    }

    private void deleteRecursively(Path root) {
        try (Stream<Path> walk = Files.walk(root)) {
            walk.sorted(Comparator.reverseOrder())
                    .forEach(path -> {
                        try {
                            Files.deleteIfExists(path);
                        } catch (IOException ignored) {
                        }
                    });
        } catch (IOException ignored) {
        }
    }
}
