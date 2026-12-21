package com.kassmon.basic.core.lexer;

import com.kassmon.exceptions.LexerException;

import java.util.ArrayList;
import java.util.regex.Matcher;

import static com.kassmon.basic.core.lexer.TokenType.*;

public class Lexer {

    private String input;
    private final ArrayList<TokenPattern> tokenPatterns = new ArrayList<>();
    private final ArrayList<String> keywords = new ArrayList<>();
    private int lineNumber = 1;
    
    public Lexer(String input) {
        this.input = input;
    }
    
    public void addKeyword(String keyword) {
        if (keywords.contains(keyword)) return;
        keywords.add(keyword);
    }
    
    public void initTokens() {
        
        for (String keyword : keywords) {
            addTokenPattern(keyword + "\\b", KEYWORD);
        }
        
    	addTokenPattern("\\/\\/.*", COMMENT);
        addTokenPattern("[ \\t]+", SPACE);
        addTokenPattern("(?:\\r\\n|\\n|\\r)", NEWLINE);
        
        addTokenPattern("-?[0-9]+\\b", INTEGER);
        addTokenPattern("(true|false)\\b", BOOLEAN);
        addTokenPattern("'.'\\b", CHARACTER);
        addTokenPattern("\".*\"\\b", STRING);
        
    }
    
    public void addTokenPattern(String regex, TokenType type) {
        tokenPatterns.add(new TokenPattern(regex, type));
    }
    
    public Token lex(boolean peek) {
        StringBuilder unknownCharacters = new StringBuilder();
        while (true) {
            Token token = getToken(true);
            if (token == null){
                unknownCharacters.append(input.charAt(0));
                continue;
            }
            if (!unknownCharacters.isEmpty())
                throw new LexerException("unknown token: " + unknownCharacters);
            
            if (token.getType() == SPACE){
                getToken(false);
                continue;
            }
            if (token.getType() == COMMENT) {
                getToken(false);
                continue;
            }
            if (token.getType() == NEWLINE) {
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
    
    public ArrayList<LexerException> verifyInput() {
        String backupInput = input;
        int backupLine = lineNumber;
        ArrayList<LexerException> exceptions = new ArrayList<>();
        while (true) {
            try {
                Token token = lex(false);
                if (token.getType() == EOF) break;
            } catch (LexerException e) {
                exceptions.add(e);
            }
        }
        input = backupInput;
        lineNumber = backupLine;
        return exceptions;
    }
    
}