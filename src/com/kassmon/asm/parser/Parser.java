package com.kassmon.asm.parser;

import com.kassmon.asm.ast.Script;
import com.kassmon.asm.ast.statment.command.Command;
import com.kassmon.asm.ast.statment.command.CommandId;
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

import static com.kassmon.asm.ast.statment.command.CommandId.*;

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
		if (token.getType() == TokenType.LABEL) return parseLabel();
		if (token.getType() == TokenType.STATEMENT) return parseCommand();
		if (token.getType() == TokenType.EOF) return new Eof(token.getLine());
		return null;
	}
	
	private Label parseLabel() {
		Token token = lexer.lex(false);
		return new Label(token.getLexeme().substring(1), token.getLine());
	}
	
	private Command parseCommand() {
		Token token = lexer.lex(false);
		CommandId commandId = getCommandId(token.getLexeme());
		
		switch(commandId) {
			case NOP -> {
				return new Command(NOP, nullArg(), nullArg(), token.getLine());
			}
			
			case ADD -> {
				return new Command(ADD, parseArgument(), parseArgument(), token.getLine());
			}
			case SUB -> {
				return new Command(SUB, parseArgument(), parseArgument(), token.getLine());
			}
			case MUL -> {
				return new Command(MUL, parseArgument(), parseArgument(), token.getLine());
			}
			case DIV -> {
				return new Command(DIV, parseArgument(), parseArgument(), token.getLine());
			}
			case MOD -> {
				return new Command(MOD, parseArgument(), parseArgument(), token.getLine());
			}
			
			case NOT -> {
				return new Command(NOT, parseArgument(), nullArg(), token.getLine());
			}
			case OR -> {
				return new Command(OR, parseArgument(), nullArg(), token.getLine());
			}
			case AND -> {
				return new Command(AND, parseArgument(), nullArg(), token.getLine());
			}
			case XOR -> {
				return new Command(XOR, parseArgument(), nullArg(), token.getLine());
			}
			
			case JMP -> {
				return new Command(JMP, parseArgument(), nullArg(), token.getLine());
			}
			
			case LOAD -> {
				return new Command(LOAD, parseArgument(), parseArgument(), token.getLine());
			}
			case STORE -> {
				return new Command(STORE, parseArgument(), parseArgument(), token.getLine());
			}
			case MOV -> {
				return new Command(MOV, parseArgument(), parseArgument(), token.getLine());
			}
			
			case CMP -> {
				return new Command(CMP, parseArgument(), parseArgument(), token.getLine());
			}
			case JEQ -> {
				return new Command(JEQ, parseArgument(), nullArg(), token.getLine());
			}
			case JNE -> {
				return new Command(JNE, parseArgument(), nullArg(), token.getLine());
			}
			case JLT -> {
				return new Command(JLT, parseArgument(), nullArg(), token.getLine());
			}
			case JGT -> {
				return new Command(JGT, parseArgument(), nullArg(), token.getLine());
			}
			
			default -> {
				return null;
			}
		}
	}
	
	private CommandId getCommandId(String command) {
		return switch (command) {
			case "add" -> ADD;
			case "sub" -> CommandId.SUB;
			case "mul" -> CommandId.MUL;
			case "div" -> CommandId.DIV;
			case "mod" -> CommandId.MOD;
			
			case "not" -> CommandId.NOT;
			case "or" -> CommandId.OR;
			case "and" -> CommandId.AND;
			case "xor" -> CommandId.XOR;
			
			case "jmp" -> CommandId.JMP;
			case "load" -> CommandId.LOAD;
			case "store" -> CommandId.STORE;
			case "mov" -> CommandId.MOV;
			
			case "cmp" -> CommandId.CMP;
			case "jeq" -> CommandId.JEQ;
			case "jne" -> CommandId.JNE;
			case "jlt" -> CommandId.JLT;
			case "jgt" -> CommandId.JGT;
			case "nop" -> CommandId.NOP;
			
			default -> throw new ParserException("Unknown command: " + command);
		};
	}
	
	private Arg parseArgument() {
		Token token = lexer.lex(false);
		
		switch (token.getType()) {
			case STATEMENT ->
				throw new ParserException("Unexpected statement token on line " + token.getLine());
			case REGISTER_KEYWORD -> {
					return new Arg(token.getLexeme(), ArgType.REGISTER_KEYWORD, token.getLine());
			}
			case INTEGER -> {
				return new Arg(token.getLexeme(), ArgType.INTEGER, token.getLine());
			}
			case HEX -> {
				return new Arg(token.getLexeme().substring(2), ArgType.HEX, token.getLine());
			}
			case REGISTER -> {
				return new Arg(token.getLexeme().substring(1), ArgType.REGISTER, token.getLine());
			}
			case LABEL -> {
				return new Arg(token.getLexeme().substring(1), ArgType.LABEL, token.getLine());
			}
			
			default -> throw new ParserException("Unexpected token type: " + token.getType());
			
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
