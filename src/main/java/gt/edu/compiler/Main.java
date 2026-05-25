package gt.edu.compiler;

import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Main {
    public static void main(String[] args) throws IOException {
        if (args.length == 0) {
            System.err.println("Uso: mvn exec:java -Dexec.args=\"examples/valido.gp\"");
            System.exit(1);
        }

        String sourceFile = args[0];
        String sourceCode = Files.readString(Path.of(sourceFile));

        ProjectManagerLexer lexer = new ProjectManagerLexer(CharStreams.fromString(sourceCode));
        CompilerErrorListener lexicalErrors = new CompilerErrorListener("Error léxico");
        lexer.removeErrorListeners();
        lexer.addErrorListener(lexicalErrors);

        CommonTokenStream tokens = new CommonTokenStream(lexer);
        ProjectManagerParser parser = new ProjectManagerParser(tokens);
        CompilerErrorListener syntaxErrors = new CompilerErrorListener("Error sintáctico");
        parser.removeErrorListeners();
        parser.addErrorListener(syntaxErrors);

        ProjectManagerParser.ProgramContext tree = parser.program();

        if (lexicalErrors.hasErrors()) {
            printErrors("ERRORES LÉXICOS", lexicalErrors);
            System.exit(1);
        }

        if (syntaxErrors.hasErrors()) {
            printErrors("ERRORES SINTÁCTICOS", syntaxErrors);
            System.exit(1);
        }

        SemanticAnalyzer analyzer = new SemanticAnalyzer();
        analyzer.visit(tree);
        SymbolTable symbols = analyzer.getSymbols();

        if (symbols.hasErrors()) {
            System.out.println("ERRORES SEMÁNTICOS");
            for (String error : symbols.getSemanticErrors()) {
                System.out.println(" - " + error);
            }
            System.exit(1);
        }

        CodeGenerator generator = new CodeGenerator(symbols);
        System.out.println("COMPILACIÓN EXITOSA\n");
        System.out.println(generator.generateIntermediateCode());
        System.out.println("JSON GENERADO");
        System.out.println(generator.generateJson());
    }

    private static void printErrors(String title, CompilerErrorListener listener) {
        System.out.println(title);
        for (String error : listener.getErrors()) {
            System.out.println(" - " + error);
        }
    }
}
