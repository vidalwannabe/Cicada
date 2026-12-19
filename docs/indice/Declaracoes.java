// Leitura sintática de Kotlin com o compilador já presente no cache Gradle.
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;
import org.jetbrains.kotlin.cli.jvm.compiler.*;
import org.jetbrains.kotlin.config.CompilerConfiguration;
import org.jetbrains.kotlin.com.intellij.openapi.util.Disposer;
import org.jetbrains.kotlin.com.intellij.psi.util.PsiTreeUtil;
import org.jetbrains.kotlin.com.intellij.psi.PsiErrorElement;
import org.jetbrains.kotlin.psi.*;

class Declaracoes {
    static void visit(KtDeclarationContainer container, String prefix, String text) {
        for (var d : container.getDeclarations()) {
            if (!(d instanceof KtNamedDeclaration named) || named.getName() == null) continue;
            String name = named.getName();
            String label = name;
            if (d instanceof KtNamedFunction f) {
                var params = f.getValueParameters().stream().map(KtParameter::getName).collect(Collectors.joining(", "));
                label += "(" + params + ")";
            }
            int start = 1 + (int) text.substring(0, d.getTextRange().getStartOffset()).chars().filter(c -> c == '\n').count();
            int end = start + (int) d.getText().chars().filter(c -> c == '\n').count();
            var refs = new LinkedHashSet<String>();
            if (!(d instanceof KtClassOrObject)) {
                for (var r : PsiTreeUtil.findChildrenOfType(d, KtNameReferenceExpression.class))
                    refs.add(r.getReferencedName());
            }
            System.out.println("D\t" + prefix + name + "\t" + label + "\t" + start + "\t" + end + "\t" + String.join(" ",refs));
            if (d instanceof KtClassOrObject c) visit(c, prefix + name + ".", text);
        }
    }
    public static void main(String[] args) throws Exception {
        var life = Disposer.newDisposable();
        try {
            var env = KotlinCoreEnvironment.createForProduction(life, new CompilerConfiguration(), EnvironmentConfigFiles.JVM_CONFIG_FILES);
            var factory = new KtPsiFactory(env.getProject(), false);
            for (String file : args) {
                var text = Files.readString(Path.of(file)).replace("\r\n", "\n");
                var kt = factory.createFile(Path.of(file).getFileName().toString(), text);
                var err = PsiTreeUtil.findChildOfType(kt, PsiErrorElement.class);
                if (err != null) throw new IllegalArgumentException(file + " " + err.getErrorDescription());
                System.out.println("F\t" + file + "\t" + kt.getPackageFqName());
                for (var i : kt.getImportDirectives())
                    if (i.getImportedFqName() != null)
                        System.out.println("I\t" + i.getImportedFqName() + (i.isAllUnder() ? ".*" : "") + "\t" + Objects.toString(i.getAliasName(), ""));
                visit(kt, "", text);
            }
        } finally { Disposer.dispose(life); }
    }
}
