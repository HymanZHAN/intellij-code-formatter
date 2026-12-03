package com.intellij.formatter.bootstrap;

import com.intellij.formatting.service.CoreFormattingService;
import com.intellij.formatting.service.FormattingService;
import com.intellij.java.frontback.psi.impl.syntax.JavaSyntaxDefinitionExtension;
import com.intellij.lang.LanguageASTFactory;
import com.intellij.lang.LanguageFormatting;
import com.intellij.lang.LanguageParserDefinitions;
import com.intellij.lang.java.JavaFormattingModelBuilder;
import com.intellij.lang.java.JavaLanguage;
import com.intellij.lang.java.JavaParserDefinition;
import com.intellij.lang.java.syntax.JavaElementTypeConverterExtension;
import com.intellij.openapi.Disposable;
import com.intellij.openapi.extensions.impl.ExtensionsAreaImpl;
import com.intellij.platform.syntax.psi.CommonElementTypeConverterFactory;
import com.intellij.platform.syntax.psi.ElementTypeConverters;
import com.intellij.platform.syntax.psi.LanguageSyntaxDefinitions;
import com.intellij.psi.impl.source.codeStyle.FormatCommentsProcessor;
import com.intellij.psi.impl.source.codeStyle.PostFormatProcessor;
import com.intellij.psi.impl.source.codeStyle.PreFormatProcessor;
import com.intellij.psi.impl.source.tree.JavaASTFactory;
import lombok.experimental.UtilityClass;
import java.util.List;
import static com.intellij.platform.syntax.psi.ElementTypeConverterKt.compositeElementTypeConverter;

/** Registers the Java parser and formatter against the pinned IntelliJ Platform version. */
@UtilityClass
public class LanguageExtensionsRegistrar {
    private static boolean registered;

    @SuppressWarnings("deprecation")
    public static synchronized void registerJava(ExtensionsAreaImpl area, Disposable disposable) {
        if (registered) {
            return;
        }
        area.<FormattingService>getExtensionPoint("com.intellij.formattingService")
            .registerExtension(new CoreFormattingService(), disposable);
        area.<PreFormatProcessor>getExtensionPoint("com.intellij.preFormatProcessor")
            .registerExtension(new FormatCommentsProcessor(), disposable);
        try {
            // IDEA's brace processor is package-private; plugins normally instantiate it reflectively.
            var constructor = Class.forName("com.intellij.psi.impl.source.codeStyle.BracePostFormatProcessor")
                                   .getDeclaredConstructor();
            constructor.setAccessible(true);
            area.<PostFormatProcessor>getExtensionPoint("com.intellij.postFormatProcessor")
                .registerExtension((PostFormatProcessor) constructor.newInstance(), disposable);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot register Java brace formatting", e);
        }
        LanguageParserDefinitions.INSTANCE.addExplicitExtension(JavaLanguage.INSTANCE, new JavaParserDefinition());
        LanguageASTFactory.INSTANCE.addExplicitExtension(JavaLanguage.INSTANCE, new JavaASTFactory());
        LanguageFormatting.INSTANCE.addExplicitExtension(JavaLanguage.INSTANCE, new JavaFormattingModelBuilder());
        LanguageSyntaxDefinitions.getINSTANCE()
                                 .addExplicitExtension(JavaLanguage.INSTANCE, new JavaSyntaxDefinitionExtension());
        var converter = compositeElementTypeConverter(
                List.of(new JavaElementTypeConverterExtension().getElementTypeConverter(),
                        new CommonElementTypeConverterFactory().getElementTypeConverter()));
        ElementTypeConverters.getInstance().addExplicitExtension(JavaLanguage.INSTANCE, () -> converter);
        registered = true;
    }

    public static synchronized void reset() {
        registered = false;
    }
}
