package com.kassmon.asm.parser;

import com.kassmon.asm.ast.Script;
import com.kassmon.asm.ast.statment.command.Command;
import com.kassmon.asm.ast.statment.info.Eof;
import com.kassmon.asm.ast.statment.info.Label;
import com.kassmon.asm.lexer.Lexer;
import com.kassmon.asm.lexer.Token;
import com.kassmon.asm.lexer.TokenType;
import com.kassmon.asm.ast.argument.Arg;
import com.kassmon.asm.ast.argument.ArgType;
import com.kassmon.asm.ast.statment.*;
import com.kassmon.exceptions.LexerException;
import com.kassmon.exceptions.ParserException;

import java.util.ArrayList;

@SuppressWarnings("unused")
public class Parser{
	
	protected Lexer lexer;
	protected final ArrayList<ParserException> exceptions = new ArrayList<>();
	
	public Parser(String script) {
		this.lexer = new Lexer(script);
	}

	public Script parse() {
		Script script = new Script();
		Statement statement;
		
		while (true) {
			try {
				statement = parseStatement();
				script.addStatement(statement);
				if (statement instanceof Eof) break;
			} catch (ParserException e) {
				exceptions.add(e);
			}
		}
		return script;
	}
	
	private Statement parseStatement() {
		Token token = lexer.lex(true);
		if (token.type() == TokenType.LABEL) return parseLabel();
		if (token.type() == TokenType.STATEMENT) return parseCommand();
		if (token.type() == TokenType.EOF) return new Eof(token.line());
		return null;
	}
	
	private Label parseLabel() {
		Token token = lexer.lex(false);
		return new Label(token.lexeme().substring(1), token.line());
	}
	
	private Command parseCommand() {
		Token token = lexer.lex(false);
		String commandId = token.lexeme();
		
		return switch(commandId) {
			case "nop" -> new Command("nop", nullArg(), nullArg(), token.line());
			
			case "add" -> new Command("add", parseArgument(), parseArgument(), token.line());
			case "sub" -> new Command("sub", parseArgument(), parseArgument(), token.line());
			case "mul" -> new Command("mul", parseArgument(), parseArgument(), token.line());
			case "div" -> new Command("div", parseArgument(), parseArgument(), token.line());
			case "mod" -> new Command("mod", parseArgument(), parseArgument(), token.line());
			
			case "not" -> new Command("not", parseArgument(), nullArg(), token.line());
			case "or" -> new Command("or", parseArgument(), nullArg(), token.line());
			case "and" -> new Command("and", parseArgument(), nullArg(), token.line());
			case "xor" -> new Command("xor", parseArgument(), nullArg(), token.line());
			
			case "jmp" -> new Command("jmp", parseArgument(), nullArg(), token.line());
			case "mov" -> new Command("mov", parseArgument(), parseArgument(), token.line());
			
			case "cmp" -> new Command("cmp", parseArgument(), parseArgument(), token.line());
			case "je" -> new Command("je", parseArgument(), nullArg(), token.line());
			case "jne" -> new Command("jne", parseArgument(), nullArg(), token.line());
			case "jg" -> new Command("jg", parseArgument(), nullArg(), token.line());
			case "jge" -> new Command("jge", parseArgument(), nullArg(), token.line());
			case "jl" -> new Command("jl", parseArgument(), nullArg(), token.line());
			case "jle" -> new Command("jle", parseArgument(), nullArg(), token.line());
			
			default -> throw new ParserException("Unknown command on line " + token.line());
		};
	}
	
	private Arg parseArgument() {
		Token token = lexer.lex(false);
		
		switch (token.type()) {
			case STATEMENT ->
				throw new ParserException("Unexpected statement token on line " + token.line());
			case REGISTER_KEYWORD -> {
					return new Arg(token.lexeme(), ArgType.REGISTER_KEYWORD, token.line());
			}
			case INTEGER -> {
				return new Arg(token.lexeme(), ArgType.INTEGER, token.line());
			}
			case HEX -> {
				return new Arg(token.lexeme().substring(2), ArgType.HEX, token.line());
			}
			case REGISTER -> {
				return new Arg(token.lexeme().substring(1), ArgType.REGISTER, token.line());
			}
			case LABEL -> {
				return new Arg(token.lexeme().substring(1), ArgType.LABEL, token.line());
			}
			
			default -> throw new ParserException("Unexpected token type: " + token.type());
			
		}
	}
	
	private Arg nullArg() {
		return new Arg("", ArgType.NONE, -1);
	}
	
	//error handling
	public boolean hasLexerExceptions() {
		return lexer.hasExceptions();
	}
	
	public ArrayList<LexerException> getLexerExceptions() {
		return lexer.getExceptions();
	}
	
	public boolean hasParserExceptions() {
		return !exceptions.isEmpty();
	}
	
	public ArrayList<ParserException> getParserExceptions() {
		return exceptions;
	}
	
}
