import java.util.List;

public class Parser {
    private List<Token> tokens;
    private int pos = 0;
    private SymbolTable symbolTable;

    public Parser(List<Token> tokens, SymbolTable symbolTable) {
        this.tokens = tokens;
        this.symbolTable = symbolTable;
    }

    private Token currentToken() {
        return tokens.get(pos);
    }

    private void consume(TokenType type) {
        if (currentToken().getType() == type) {
            pos++;
        } else {
            throw new RuntimeException("Syntax Error: Expected " + type + " but found " + currentToken().getType());
        }
    }

    public void parse() {
        while (currentToken().getType() != TokenType.EOF) {
            parseStatement();
        }
    }



private void parseStatement() {
    if (currentToken().getType() == TokenType.DATA_TYPE) {
        String type = currentToken().getValue(); 
        consume(TokenType.DATA_TYPE);

        String varName = currentToken().getValue(); 
        consume(TokenType.IDENTIFIER);

        if (symbolTable.exists(varName)) {
            throw new RuntimeException("Semantic Error: Variable '" + varName + "' already declared.");
        }
        symbolTable.add(varName, type);

        if (currentToken().getType() == TokenType.ASSIGN) {
            consume(TokenType.ASSIGN);
            
            int finalResult = 0;

            // ১. প্রথম সংখ্যাটি নেওয়া
            if (currentToken().getType() == TokenType.NUMBER) {
                finalResult = Integer.parseInt(currentToken().getValue());
                consume(TokenType.NUMBER);
            } else if (currentToken().getType() == TokenType.IDENTIFIER) {
                // ভেরিয়েবল থেকে মান নেওয়ার লজিক (ভবিষ্যতের জন্য)
                consume(TokenType.IDENTIFIER);
            }

            // ২. বিভিন্ন অপারেটর (+, -, *, /) চেক করা
            while (currentToken().getType() == TokenType.PLUS || 
                   currentToken().getType() == TokenType.MINUS || 
                   currentToken().getType() == TokenType.MULTIPLY || 
                   currentToken().getType() == TokenType.DIVIDE) {
                
                TokenType operator = currentToken().getType();
                pos++; // অপারেটর স্কিপ করা

                if (currentToken().getType() == TokenType.NUMBER) {
                    int nextValue = Integer.parseInt(currentToken().getValue());
                    consume(TokenType.NUMBER);

                    // অপারেটর অনুযায়ী কাজ করা
                    if (operator == TokenType.PLUS) finalResult += nextValue;
                    else if (operator == TokenType.MINUS) finalResult -= nextValue;
                    else if (operator == TokenType.MULTIPLY) finalResult *= nextValue;
                    else if (operator == TokenType.DIVIDE) {
                        if (nextValue == 0) throw new RuntimeException("Runtime Error: Division by zero!");
                        finalResult /= nextValue;
                    }
                }
            }
            
            System.out.println("Success: '" + varName + "' calculated result: " + finalResult);
        }
        consume(TokenType.SEMICOLON);
    } else {
        pos++;
    }
}
}