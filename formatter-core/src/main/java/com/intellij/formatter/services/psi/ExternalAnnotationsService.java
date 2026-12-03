package com.intellij.formatter.services.psi;

import com.intellij.codeInsight.BaseExternalAnnotationsManager;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.PsiManager;
import com.intellij.psi.PsiModifierListOwner;
import org.jetbrains.annotations.NotNull;
import java.util.List;

/** Provides an empty external-annotation index for standalone Java type formatting. */
public class ExternalAnnotationsService extends BaseExternalAnnotationsManager {
    public ExternalAnnotationsService(PsiManager psiManager) {
        super(psiManager);
    }

    @Override
    protected boolean hasAnyAnnotationsRoots() {
        return false;
    }

    @Override
    protected @NotNull List<VirtualFile> getExternalAnnotationsRoots(@NotNull VirtualFile file) {
        return List.of();
    }

    @Override
    public boolean hasConfiguredAnnotationRoot(@NotNull PsiModifierListOwner owner) {
        return false;
    }
}
