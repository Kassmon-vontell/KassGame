package com.kassmon.asm.runtime;

import com.kassmon.asm.ast.Script;
import com.kassmon.asm.ast.argument.Arg;
import com.kassmon.asm.ast.argument.ArgType;
import com.kassmon.asm.ast.statment.Statement;
import com.kassmon.asm.ast.statment.command.Command;
import com.kassmon.asm.ast.statment.info.Eof;
import com.kassmon.asm.ast.statment.info.Label;
import com.kassmon.asm.checker.Checker;
import com.kassmon.asm.parser.Parser;
import com.kassmon.exceptions.LexerException;
import com.kassmon.exceptions.ParserException;
import com.kassmon.exceptions.ScriptException;

import java.util.ArrayList;
import java.util.HashMap;

@SuppressWarnings("unused")
public class Interrupter{
	
	protected Parser parser;
	protected Checker checker;
	
	protected String errorReport = "";
	
	protected ArrayList<Statement> commands;
	protected HashMap<String, Integer> labelPointers;
	protected int programCounter = 0;
	protected int[] registers;
	protected HashMap<String, Integer> registerKeywords;
	protected Boolean isEqualFlag = false;
	protected Boolean isGreaterFlag = false;
	
	
	public Interrupter(int registerCount){
		registers = new int[registerCount];
		registerKeywords = new HashMap<>();
	}
	
	//Script Loading Methods
	public void loadScript(Script script){
		ArrayList<Statement> commands = new ArrayList<>();
		HashMap<String, Integer> labelPointers = new HashMap<>();
		int counter = 0;
		while(true) {
			Statement statement = script.getStatement(counter++);
			if(statement instanceof Command) commands.add(statement);
			if (statement instanceof Label label)
				labelPointers.put(label.getName(), commands.size());
			if(statement instanceof Eof) {
				commands.add(statement);
				break;
			}
		}
		this.commands = commands;
		this.labelPointers = labelPointers;
	}
	
	public void loadScript(String script){
		this.parser = new Parser(script);
		Script parsedScript = parser.parse();
		this.checker = new Checker(parsedScript);
		generateErrorReport();
		if (parser.hasLexerExceptions() || parser.hasParserExceptions() || checker.hasErrors()) {
			throw new ScriptException("Script loading failed. Check error report for details.");
		}else {
			this.loadScript(parsedScript);
			this.parser = null;
			this.checker = null;
		}
	}
	
	//execution Methods
	private void runCommand(Command command) {
		switch(command.getType()) {
			case "nop" -> runNopCommand(command);
			case "add" -> runAddCommand(command);
			case "sub" -> runSubCommand(command);
			case "mul" -> runMulCommand(command);
			case "div" -> runDivCommand(command);
			case "mod" -> runModCommand(command);
			
			case "not" -> runNotCommand(command);
			case "or" -> runOrCommand(command);
			case "and" -> runAndCommand(command);
			case "xor" -> runXorCommand(command);
			
			case "jmp" -> runJmpCommand(command);
			case "mov" -> runMovCommand(command);
		}
	}
	
	private void advanceProgramCounter(Command command) {
		if (command.getType().equals("jmp")) return;
		
		programCounter++;
	}
	
	private int getArgValue(Arg arg) {
		switch (arg.type()) {
			case INTEGER -> {
				return Integer.parseInt(arg.value());
			}
			case HEX -> {
				return Integer.parseInt(arg.value().substring(2), 16);
			}
			case REGISTER -> {
				int registerIndex = Integer.parseInt(arg.value().substring(1));
				if(registerIndex < 0 || registerIndex >= registers.length){
					throw new ScriptException("Invalid register index: " + registerIndex);
				}
				return registers[registerIndex];
			}
			case REGISTER_KEYWORD -> {
				return getRegisterKeywordValue(arg);
			}
			default ->
				throw new ScriptException("Unsupported argument type: " + arg.type());
		}
	}
	
	private void setValue(Arg arg, int value) {
		if (arg.type() == ArgType.REGISTER) {
			int registerIndex = Integer.parseInt(arg.value().substring(1));
			if(registerIndex < 0 || registerIndex >= registers.length){
				throw new ScriptException("Invalid register index: " + registerIndex);
			}
			registers[registerIndex] = value;
		} else if (arg.type() == ArgType.REGISTER_KEYWORD) {
			registerKeywords.put(arg.value(), value);
		} else {
			throw new ScriptException("Cannot set value for argument type: " + arg.type());
		}
	}
	
	private int getRegisterKeywordValue(Arg arg) {
		return registerKeywords.getOrDefault(arg.value(), 0);
	}
	
	//command execution methods
	private void runNopCommand(Command command) {}
	private void runAddCommand(Command command) {
		if (command.getLeft().type() != ArgType.REGISTER)
			throw new ScriptException("Left argument of 'add' command must be a register.");
		int leftValue = getArgValue(command.getLeft());
		int rightValue = getArgValue(command.getRight());
		setValue(command.getLeft(), leftValue + rightValue);
	}
	private void runSubCommand(Command command) {
		if (command.getLeft().type() != ArgType.REGISTER)
			throw new ScriptException("Left argument of 'sub' command must be a register.");
		int leftValue = getArgValue(command.getLeft());
		int rightValue = getArgValue(command.getRight());
		setValue(command.getLeft(), leftValue - rightValue);
	}
	private void runMulCommand(Command command) {
		if (command.getLeft().type() != ArgType.REGISTER)
			throw new ScriptException("Left argument of 'mul' command must be a register.");
		int leftValue = getArgValue(command.getLeft());
		int rightValue = getArgValue(command.getRight());
		setValue(command.getLeft(), leftValue * rightValue);
	}
	private void runDivCommand(Command command) {
		if (command.getLeft().type() != ArgType.REGISTER)
			throw new ScriptException("Left argument of 'div' command must be a register.");
		int leftValue = getArgValue(command.getLeft());
		int rightValue = getArgValue(command.getRight());
		if (rightValue == 0)
			throw new ScriptException("Division by zero.");
		setValue(command.getLeft(), leftValue / rightValue);
	}
	private void runModCommand(Command command) {
		if (command.getLeft().type() != ArgType.REGISTER)
			throw new ScriptException("Left argument of 'mod' command must be a register.");
		int leftValue = getArgValue(command.getLeft());
		int rightValue = getArgValue(command.getRight());
		if (rightValue == 0)
			throw new ScriptException("Division by zero.");
		setValue(command.getLeft(), leftValue % rightValue);
	}
	
	private void runNotCommand(Command command) {
		if (command.getLeft().type() != ArgType.REGISTER)
			throw new ScriptException("Left argument of 'not' command must be a register.");
		int leftValue = getArgValue(command.getLeft());
		setValue(command.getLeft(), ~leftValue);
	}
	private void runOrCommand(Command command) {
		if (command.getLeft().type() != ArgType.REGISTER)
			throw new ScriptException("Left argument of 'or' command must be a register.");
		int leftValue = getArgValue(command.getLeft());
		int rightValue = getArgValue(command.getRight());
		setValue(command.getLeft(), leftValue | rightValue);
	}
	private void runAndCommand(Command command) {
		if (command.getLeft().type() != ArgType.REGISTER)
			throw new ScriptException("Left argument of 'and' command must be a register.");
		int leftValue = getArgValue(command.getLeft());
		int rightValue = getArgValue(command.getRight());
		setValue(command.getLeft(), leftValue & rightValue);
	}
	private void runXorCommand(Command command) {
		if (command.getLeft().type() != ArgType.REGISTER)
			throw new ScriptException("Left argument of 'xor' command must be a register.");
		int leftValue = getArgValue(command.getLeft());
		int rightValue = getArgValue(command.getRight());
		setValue(command.getLeft(), leftValue ^ rightValue);
	}
	
	private void runJmpCommand(Command command) {
		String labelName = command.getLeft().value();
		if (!labelPointers.containsKey(labelName))
			throw new ScriptException("Label '" + labelName + "' not found.");
		programCounter = labelPointers.get(labelName);
	}
	private void runMovCommand(Command command) {
		if (command.getLeft().type() != ArgType.REGISTER && command.getLeft().type() != ArgType.REGISTER_KEYWORD)
			throw new ScriptException("Left argument of 'mov' command must be a register address or named register.");
		setValue(command.getLeft(), getArgValue(command.getRight()));
	}
	
	private void runCmpCommand(Command command) {
		//TODO: Implement comparison logic and set flags accordingly
	}
	private void runJeCommand(Command command) {
		if (!isEqualFlag) return;
		String labelName = command.getLeft().value();
		if (!labelPointers.containsKey(labelName))
			throw new ScriptException("Label '" + labelName + "' not found.");
		programCounter = labelPointers.get(labelName);
	}
	private void runJneCommand(Command command) {
		if (isEqualFlag) return;
		String labelName = command.getLeft().value();
		if (!labelPointers.containsKey(labelName))
			throw new ScriptException("Label '" + labelName + "' not found.");
		programCounter = labelPointers.get(labelName);
	}
	private void runJgCommand(Command command) {
		if (isEqualFlag) return;
		if (!isGreaterFlag) return;
		String labelName = command.getLeft().value();
		if (!labelPointers.containsKey(labelName))
			throw new ScriptException("Label '" + labelName + "' not found.");
		programCounter = labelPointers.get(labelName);
	}
	private void runJgeCommand(Command command) {
		if (!isGreaterFlag && !isEqualFlag) return;
		String labelName = command.getLeft().value();
		if (!labelPointers.containsKey(labelName))
			throw new ScriptException("Label '" + labelName + "' not found.");
		programCounter = labelPointers.get(labelName);
	}
	private void runJlCommand(Command command) {
		if (isEqualFlag) return;
		if (isGreaterFlag) return;
		String labelName = command.getLeft().value();
		if (!labelPointers.containsKey(labelName))
			throw new ScriptException("Label '" + labelName + "' not found.");
		programCounter = labelPointers.get(labelName);
	}
	private void runJleCommand(Command command) {
		if (!isGreaterFlag && !isEqualFlag) return;
		String labelName = command.getLeft().value();
		if (!labelPointers.containsKey(labelName))
			throw new ScriptException("Label '" + labelName + "' not found.");
		programCounter = labelPointers.get(labelName);
	}
	
	
	
	
	
	
	
	//Error Handling Methods
	private void generateErrorReport() {
		StringBuilder errorReport = new StringBuilder();
		if (parser.hasLexerExceptions()) {
			errorReport.append("Lexer Exceptions:").append(System.lineSeparator());
			for (LexerException e : parser.getLexerExceptions()) {
				errorReport.append(e.getMessage()).append(System.lineSeparator());
			}
		}
		if (parser.hasParserExceptions()) {
			errorReport.append("Parser Exceptions:").append(System.lineSeparator());
			for (ParserException e : parser.getParserExceptions()) {
				errorReport.append(e.getMessage()).append(System.lineSeparator());
			}
		}
		if (checker.hasErrors()){
			errorReport.append("ASM Exceptions:").append(System.lineSeparator());
			for(ParserException e: checker.getErrors()){
				errorReport.append(e.getMessage()).append(System.lineSeparator());
			}
		}
		if (errorReport.isEmpty()) errorReport.append("No errors found.").append(System.lineSeparator());
		this.errorReport = errorReport.toString();
	}
	
	public String getErrorReport() {
		return errorReport;
	}
	
}
