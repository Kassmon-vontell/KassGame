package com.kassmon.asm.runtime;

import com.kassmon.asm.ast.Script;
import com.kassmon.asm.checker.Checker;
import com.kassmon.asm.parser.Parser;
import com.kassmon.exceptions.LexerException;
import com.kassmon.exceptions.ParserException;

import java.util.ArrayList;

@SuppressWarnings("unused")
public class Interrupter{
	
	protected Script script;
	protected int[] registers;
	
	protected Parser parser;
	protected Checker checker;
	
	protected String errorReport = "";
	
	
	public Interrupter(int registerCount){
		registers = new int[registerCount];
	
	}
	
	//Script Loading Methods
	public void loadScript(Script script){
		this.script = script;
	}
	
	public void loadScript(String script){
		this.parser = new Parser(script);
		this.script = parser.parse();
		checker = new Checker(this.script);
		checker.verify();
		generateErrorReport();
		if (errorReport.equals("No errors found.")) {
			parser = null;
			checker = null;
		}
	}
	
	//execution Methods
	
	
	
	//Error Handling Methods
	private boolean lexerError() {
		return parser.hasLexerExceptions();
	}
	
	private boolean parserError() {
		return parser.hasParserExceptions();
	}
	
	private boolean asmError() {
		return checker.hasErrors();
	}
	
	private ArrayList<LexerException> getLexerExceptions() {
		return parser.getLexerExceptions();
	}
	
	private ArrayList<ParserException> getParserExceptions() {
		return parser.getParserExceptions();
	}
	
	private ArrayList<ParserException> getAsmExceptions() {
		return checker.getErrors();
	}
	
	private void generateErrorReport() {
		StringBuilder errorReport = new StringBuilder();
		if (lexerError()) {
			errorReport.append("Lexer Exceptions:").append(System.lineSeparator());
			for (LexerException e : getLexerExceptions()) {
				errorReport.append(e.getMessage()).append(System.lineSeparator());
			}
		}
		if (parserError()) {
			errorReport.append("Parser Exceptions:").append(System.lineSeparator());
			for (ParserException e : getParserExceptions()) {
				errorReport.append(e.getMessage()).append(System.lineSeparator());
			}
		}
		if (asmError()){
			errorReport.append("ASM Exceptions:").append(System.lineSeparator());
			for(ParserException e: getAsmExceptions()){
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
