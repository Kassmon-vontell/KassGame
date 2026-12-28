package com.kassmon.asm.lexer;

import java.util.ArrayList;
import java.util.regex.Matcher;
import com.kassmon.exceptions.LexerException;

import static com.kassmon.asm.lexer.TokenType.*;

@SuppressWarnings("unused")
public class Lexer {

    private String input;
    private final ArrayList<TokenPattern> tokenPatterns = new ArrayList<>();
    private int lineNumber = 1;
    
    private final ArrayList<LexerException> exceptions = new ArrayList<>();
    
    public Lexer(String input) {
        this.input = input;
        initTokens();
    }
    
    public void initTokens() {
        addTokenPattern("nop\\b",STATEMENT);
        
        addTokenPattern("add\\b",STATEMENT);
        addTokenPattern("sub\\b",STATEMENT);
        addTokenPattern("mul\\b",STATEMENT);
        addTokenPattern("div\\b",STATEMENT);
        addTokenPattern("mod\\b",STATEMENT);
        
        addTokenPattern("not\\b",STATEMENT);
        addTokenPattern("or\\b",STATEMENT);
        addTokenPattern("and\\b",STATEMENT);
        addTokenPattern("xor\\b",STATEMENT);
        
        addTokenPattern("jmp\\b",STATEMENT);
        addTokenPattern("mov\\b",STATEMENT);
        
        addTokenPattern("cmp\\b",STATEMENT);
        addTokenPattern("je\\b",STATEMENT);
        addTokenPattern("jne\\b",STATEMENT);
        addTokenPattern("jg\\b",STATEMENT);
        addTokenPattern("jge\\b",STATEMENT);
        addTokenPattern("jl\\b",STATEMENT);
        addTokenPattern("jle\\b",STATEMENT);
        
        addTokenPattern("PORT[0-9]\\b",REGISTER_KEYWORD);
        addTokenPattern("PORT1[0-5]\\b",REGISTER_KEYWORD);
        
    	addTokenPattern("\\/\\/.*", COMMENT);
        addTokenPattern("[ \\t]+", SPACE);
        addTokenPattern("(?:\\r\\n|\\n|\\r)", NEWLINE);
        
        addTokenPattern("-?[0-9]+\\b", INTEGER);
        addTokenPattern("0x[0-9a-f]+\\b", HEX);

        addTokenPattern("r[0-9]+\\b", REGISTER);
        
        addTokenPattern(":[a-zA-Z_][a-zA-Z0-9_]*\\b", LABEL);
        
    }
    
    public void addTokenPattern(String regex, TokenType type) {
        tokenPatterns.add(new TokenPattern(regex, type));
    }
    
    public Token lex(boolean peek) {
        while (true) {
            try {
                return tokenize(peek);
            } catch (LexerException e) {
                this.exceptions.add(e);
            }
        }
    }
    
    private Token tokenize(boolean peek) {
        StringBuilder unknownCharacters = new StringBuilder();
        while (true) {
            Token token = getToken(true);
            if (token == null){
                unknownCharacters.append(input.charAt(0));
                continue;
            }
            if (!unknownCharacters.isEmpty())
                throw new LexerException("unknown token: " + unknownCharacters);
            
            if (token.type() == SPACE){
                getToken(false);
                continue;
            }
            if (token.type() == COMMENT) {
                getToken(false);
                continue;
            }
            if (token.type() == NEWLINE) {
                getToken(false);
                lineNumber++;
                continue;
            }
            return getToken(peek);
        }
    }
    
    private Token getToken(boolean peek) {
        if (input.isEmpty()) return new Token(EOF, "", lineNumber);
        for (TokenPattern tokenPattern : tokenPatterns) {
            Matcher matcher = tokenPattern.getPattern().matcher(input);
            if (!matcher.lookingAt()) continue;
            String lexeme = matcher.group();
            Token token = new Token(tokenPattern.getType(), lexeme, lineNumber);
            if (!peek) {
                input = input.substring(lexeme.length());
            }
            return token;
        }
        return null;
    }
    
    public boolean hasExceptions() {
        return !exceptions.isEmpty();
    }
    
    public ArrayList<LexerException> getExceptions() {
        return exceptions;
    }
    
}