package com.intellij.formatter.services.codestyle;

import com.intellij.openapi.Disposable;
import com.intellij.psi.codeStyle.CodeStyleSettingsService;
import com.intellij.psi.codeStyle.CodeStyleSettingsServiceListener;
import com.intellij.psi.codeStyle.CustomCodeStyleSettingsFactory;
import com.intellij.psi.codeStyle.FileTypeIndentOptionsFactory;
import com.intellij.psi.codeStyle.JavaCodeStyleSettings;
import com.intellij.psi.codeStyle.LanguageCodeStyleProvider;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import java.util.List;

/**
 * Service provider for code style settings in standalone formatting mode.
 *
 * <p>This implementation registers code style settings factories and
 * language providers for all supported file types.</p>
 *
 * @see CodeStyleSettingsService
 * @see LanguageCodeStyleProvider
 */
public class CodeStyleSettingsProvider implements CodeStyleSettingsService {
    private final List<LanguageCodeStyleProvider> languageProviders = List.of(new MinimalJavaCodeStyleProvider());
    private final List<CustomCodeStyleSettingsFactory> customFactories = List.of(JavaCodeStyleSettings::new);

    @Override
    public @NotNull List<CustomCodeStyleSettingsFactory> getCustomCodeStyleSettingsFactories() {
        return customFactories;
    }

    @Override
    public void addListener(@NotNull CodeStyleSettingsServiceListener listener, @Nullable Disposable disposable) {
    }

    @Override
    public @NotNull List<? extends FileTypeIndentOptionsFactory> getFileTypeIndentOptionsFactories() {
        return List.of();
    }

    @Override
    public @NotNull List<? extends LanguageCodeStyleProvider> getLanguageCodeStyleProviders() {
        return languageProviders;
    }
}
