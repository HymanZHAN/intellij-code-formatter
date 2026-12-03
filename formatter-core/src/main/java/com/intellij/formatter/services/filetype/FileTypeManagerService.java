package com.intellij.formatter.services.filetype;

import com.intellij.ide.highlighter.JavaFileType;
import com.intellij.openapi.fileTypes.FileNameMatcher;
import com.intellij.openapi.fileTypes.FileType;
import com.intellij.openapi.fileTypes.FileTypeManager;
import com.intellij.openapi.fileTypes.PlainTextFileType;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import org.jetbrains.annotations.NonNls;
import org.jetbrains.annotations.NotNull;
import java.util.List;

/** Java-only file type detection; unknown files are never given a language formatter. */
public class FileTypeManagerService extends FileTypeManager {
    @Override
    public @NotNull FileType getFileTypeByFileName(@NotNull @NonNls String fileName) {
        var dot = fileName.lastIndexOf('.');
        return getFileTypeByExtension(dot < 0 ? "" : fileName.substring(dot + 1));
    }

    @Override
    public @NotNull FileType getFileTypeByFile(@NotNull VirtualFile file) {
        return getFileTypeByFileName(file.getName());
    }

    @Override
    public @NotNull FileType getKnownFileTypeOrAssociate(@NotNull VirtualFile file, @NotNull Project project) {
        return getFileTypeByFile(file);
    }

    @Override
    public @NotNull FileType getFileTypeByExtension(@NotNull @NonNls String extension) {
        return "java".equalsIgnoreCase(extension) ? JavaFileType.INSTANCE : PlainTextFileType.INSTANCE;
    }

    @Override
    public @NotNull FileType getStdFileType(@NotNull @NonNls String name) {
        return "JAVA".equals(name) ? JavaFileType.INSTANCE : PlainTextFileType.INSTANCE;
    }

    @Override
    public FileType @NotNull [] getRegisteredFileTypes() {
        return new FileType[] {JavaFileType.INSTANCE, PlainTextFileType.INSTANCE};
    }

    @Override
    public boolean isFileIgnored(@NotNull @NonNls String name) {
        return false;
    }

    @Override
    public boolean isFileIgnored(@NotNull VirtualFile file) {
        return false;
    }

    @Override
    public @NotNull List<FileNameMatcher> getAssociations(@NotNull FileType type) {
        return List.of();
    }

    @Override
    public @NotNull String getIgnoredFilesList() {
        return "";
    }

    @Override
    public void setIgnoredFilesList(@NotNull String list) {
    }

    @Override
    public FileType findFileTypeByName(@NotNull String name) {
        return getStdFileType(name);
    }

    @Override
    public void associate(@NotNull FileType type, @NotNull FileNameMatcher matcher) {
    }

    @Override
    public void removeAssociation(@NotNull FileType type, @NotNull FileNameMatcher matcher) {
    }

    @Override
    public @NotNull FileType getFileTypeByFile(@NotNull VirtualFile file, byte[] content) {
        return getFileTypeByFile(file);
    }
}
