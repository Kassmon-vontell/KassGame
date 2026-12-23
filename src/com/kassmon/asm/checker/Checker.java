package com.kassmon.asm.checker;

import com.kassmon.asm.ast.Script;
import com.kassmon.asm.ast.argument.ArgType;
import com.kassmon.asm.ast.statment.command.Command;
import com.kassmon.asm.ast.statment.info.Label;
import com.kassmon.exceptions.ParserException;
import com.kassmon.asm.ast.statment.info.Eof;

import java.util.ArrayList;

@SuppressWarnings("unused")
public class Checker{
	
	private final Script script;
	private final ArrayList<ParserException> errors = new ArrayList<>();
	
	public Checker(Script script) {
		this.script = script;
	}
	
	public void verify(){
		try {
			checkForEof();
		} catch (ParserException e){
			errors.add(e);
		}
		for (int i = 0; i < script.getStatementCount(); i++) {
			try {
				check(i);
			} catch (ParserException e){
				errors.add(e);
			}
		}
	}
	
	public boolean hasErrors() {
		return !errors.isEmpty();
	}
	
	public int getErrorCount() {
		return errors.size();
	}
	
	public ParserException getError(int index) {
		return errors.get(index);
	}
	
	public ArrayList<ParserException> getErrors() {
		return errors;
	}
	
	private void check(int statementIndex) {
		if (script.getStatement(statementIndex) instanceof Command command)
			checkCommand(command);
		if (script.getStatement(statementIndex) instanceof Label label)
			checkLabel(label);
	}
	
	private void checkForEof() {
		for (int i = 0; i < script.getStatementCount(); i++){
			if(script.getStatement(i) instanceof Eof){
				if(i == script.getStatementCount() - 1) return;
				throw new ParserException("EOF statement must be the last statement in the script.");
			}
		}
		throw new ParserException("Script must end with EOF statement.");
	}
	
	private void checkLabel(Label label) {
		if (label.getName() == null || label.getName().isEmpty())
			throw new ParserException("Label name cannot be null or empty.");
	}
	
	private void checkCommand(Command command){
		switch (command.getType()){
			case NOP -> checkNopCommand(command);
			
			case ADD -> checkAddCommand(command);
			case SUB -> checkSubCommand(command);
			case MUL -> checkMulCommand(command);
			case DIV -> checkDivCommand(command);
			case MOD -> checkModCommand(command);
			
			case NOT -> checkNotCommand(command);
			case OR -> checkOrCommand(command);
			case AND -> checkAndCommand(command);
			case XOR -> checkXorCommand(command);
			
			case JMP -> checkJmpCommand(command);
			case LOAD -> checkLoadCommand(command);
			case STORE -> checkStoreCommand(command);
			case MOV -> checkMovCommand(command);
			
			case CMP -> checkCmpCommand(command);
			case JEQ -> checkJeqCommand(command);
			case JNE -> checkJneCommand(command);
			case JLT -> checkJltCommand(command);
			case JGT -> checkJgtCommand(command);
		}
	}
	
	private void checkNopCommand(Command command) {
		if (command.getLeft() == null || command.getRight() == null)
			throw new ParserException("Command NOP must have NONE arguments not Null arguments.");
		if (command.getLeft().type() != ArgType.NONE)
			throw new ParserException("Command NOP must have NONE argument not Null argument.");
		if (command.getRight().type() != ArgType.NONE)
			throw new ParserException("Command NOP must have NONE argument not Null argument.");
	}
	
	private void checkAddCommand(Command command) {
		if (command.getLeft() == null || command.getRight() == null)
			throw new ParserException("Command ADD must have 2 arguments not Null arguments.");
		
		if((command.getLeft().type()) != ArgType.REGISTER)
			throw new ParserException("Command ADD has invalid first argument");
		
		if (command.getRight().type() == ArgType.INTEGER) return;
		if (command.getRight().type() == ArgType.HEX) return;
		if (command.getRight().type() == ArgType.REGISTER) return;
		throw new ParserException("Command ADD has invalid second argument");
	}
	private void checkSubCommand(Command command) {
		if (command.getLeft() == null || command.getRight() == null)
			throw new ParserException("Command SUB must have 2 arguments not Null arguments.");
		
		if((command.getLeft().type()) != ArgType.REGISTER)
			throw new ParserException("Command SUB has invalid first argument");
		
		if (command.getRight().type() == ArgType.INTEGER) return;
		if (command.getRight().type() == ArgType.HEX) return;
		if (command.getRight().type() == ArgType.REGISTER) return;
		throw new ParserException("Command SUB has invalid second argument");
	}
	private void checkMulCommand(Command command) {
		if (command.getLeft() == null || command.getRight() == null)
			throw new ParserException("Command MUL must have 2 arguments not Null arguments.");
		
		if((command.getLeft().type()) != ArgType.REGISTER)
			throw new ParserException("Command MUL has invalid first argument");
		
		if (command.getRight().type() == ArgType.INTEGER) return;
		if (command.getRight().type() == ArgType.HEX) return;
		if (command.getRight().type() == ArgType.REGISTER) return;
		throw new ParserException("Command MUL has invalid second argument");
	}
	private void checkDivCommand(Command command) {
		if (command.getLeft() == null || command.getRight() == null)
			throw new ParserException("Command DIV must have 2 arguments not Null arguments.");
		
		if((command.getLeft().type()) != ArgType.REGISTER)
			throw new ParserException("Command DIV has invalid first argument");
		
		if (command.getRight().type() == ArgType.INTEGER) return;
		if (command.getRight().type() == ArgType.HEX) return;
		if (command.getRight().type() == ArgType.REGISTER) return;
		throw new ParserException("Command DIV has invalid second argument");
	}
	private void checkModCommand(Command command) {
		if (command.getLeft() == null || command.getRight() == null)
			throw new ParserException("Command MOD must have 2 arguments not Null arguments.");
		
		if((command.getLeft().type()) != ArgType.REGISTER)
			throw new ParserException("Command MOD has invalid first argument");
		
		if (command.getRight().type() == ArgType.INTEGER) return;
		if (command.getRight().type() == ArgType.HEX) return;
		if (command.getRight().type() == ArgType.REGISTER) return;
		throw new ParserException("Command MOD has invalid second argument");
	}
	
	private void checkNotCommand(Command command) {
		if (command.getLeft() == null || command.getRight() == null)
			throw new ParserException("Command NOT must have 1 argument not Null arguments.");
		
		if((command.getLeft().type()) != ArgType.REGISTER)
			throw new ParserException("Command NOT has invalid first argument");
		
		if (command.getRight().type() != ArgType.NONE)
			throw new ParserException("Command NOT has invalid second argument");
	}
	private void checkOrCommand(Command command) {
		if (command.getLeft() == null || command.getRight() == null)
			throw new ParserException("Command OR must have 2 arguments not Null arguments.");
		
		if((command.getLeft().type()) != ArgType.REGISTER)
			throw new ParserException("Command OR has invalid first argument");
		
		if (command.getRight().type() == ArgType.INTEGER) return;
		if (command.getRight().type() == ArgType.HEX) return;
		if (command.getRight().type() == ArgType.REGISTER) return;
		throw new ParserException("Command OR has invalid second argument");
	}
	private void checkAndCommand(Command command) {
		if (command.getLeft() == null || command.getRight() == null)
			throw new ParserException("Command AND must have 2 arguments not Null arguments.");
		
		if((command.getLeft().type()) != ArgType.REGISTER)
			throw new ParserException("Command AND has invalid first argument");
		
		if (command.getRight().type() == ArgType.INTEGER) return;
		if (command.getRight().type() == ArgType.HEX) return;
		if (command.getRight().type() == ArgType.REGISTER) return;
		throw new ParserException("Command AND has invalid second argument");
	}
	private void checkXorCommand(Command command) {
		if (command.getLeft() == null || command.getRight() == null)
			throw new ParserException("Command XOR must have 2 arguments not Null arguments.");
		
		if((command.getLeft().type()) != ArgType.REGISTER)
			throw new ParserException("Command XOR has invalid first argument");
		
		if (command.getRight().type() == ArgType.INTEGER) return;
		if (command.getRight().type() == ArgType.HEX) return;
		if (command.getRight().type() == ArgType.REGISTER) return;
		throw new ParserException("Command XOR has invalid second argument");
	}
	
	private void checkJmpCommand(Command command) {
		if (command.getLeft() == null || command.getRight() == null)
			throw new ParserException("Command JMP must have 1 argument not Null arguments.");
		
		if((command.getLeft().type()) != ArgType.LABEL)
			throw new ParserException("Command JMP has invalid first argument");
		
		if (command.getRight().type() != ArgType.NONE)
			throw new ParserException("Command JMP has invalid second argument");
	}
	private void checkLoadCommand(Command command) {
		if (command.getLeft() == null || command.getRight() == null)
			throw new ParserException("Command LOAD must have 2 arguments not Null arguments.");
		
		if(command.getLeft().type() != ArgType.REGISTER)
			throw new ParserException("Command LOAD has invalid first argument");
		
		if (command.getRight().type() == ArgType.INTEGER) return;
		if (command.getRight().type() == ArgType.HEX) return;
		if (command.getRight().type() == ArgType.REGISTER) return;
		throw new ParserException("Command LOAD has invalid second argument");
	}
	private void checkStoreCommand(Command command) {
		if (command.getLeft() == null || command.getRight() == null)
			throw new ParserException("Command STORE must have 2 arguments not Null arguments.");
		
		if(command.getLeft().type() != ArgType.REGISTER)
			throw new ParserException("Command STORE has invalid first argument");
		
		if (command.getRight().type() == ArgType.INTEGER) return;
		if (command.getRight().type() == ArgType.HEX) return;
		if (command.getRight().type() == ArgType.REGISTER) return;
		throw new ParserException("Command STORE has invalid second argument");
	}
	private void checkMovCommand(Command command) {
		if (command.getLeft() == null || command.getRight() == null)
			throw new ParserException("Command MOV must have 2 arguments not Null arguments.");
		
		if(command.getLeft().type() != ArgType.REGISTER && command.getLeft().type() != ArgType.REGISTER_KEYWORD)
			throw new ParserException("Command MOV has invalid first argument");
		
		if (command.getRight().type() == ArgType.INTEGER) return;
		if (command.getRight().type() == ArgType.HEX) return;
		if (command.getRight().type() == ArgType.REGISTER) return;
		if (command.getRight().type() == ArgType.REGISTER_KEYWORD) return;
		
		throw new ParserException("Command MOV has invalid second argument");
	}
	
	private void checkCmpCommand(Command command) {
		if (command.getLeft() == null || command.getRight() == null)
			throw new ParserException("Command CMP must have 2 arguments not Null arguments.");
		
		if(command.getLeft().type() != ArgType.REGISTER)
			throw new ParserException("Command CMP has invalid first argument");
		
		if (command.getRight().type() == ArgType.INTEGER) return;
		if (command.getRight().type() == ArgType.HEX) return;
		if (command.getRight().type() == ArgType.REGISTER) return;
		throw new ParserException("Command CMP has invalid second argument");
	}
	private void checkJeqCommand(Command command) {
		if (command.getLeft() == null || command.getRight() == null)
			throw new ParserException("Command JEQ must have 1 argument not Null arguments.");
		
		if(command.getLeft().type() != ArgType.LABEL)
			throw new ParserException("Command JEQ has invalid first argument");
		
		if (command.getRight().type() != ArgType.NONE)
			throw new ParserException("Command JEQ has invalid second argument");
	}
	private void checkJneCommand(Command command) {
		if (command.getLeft() == null || command.getRight() == null)
			throw new ParserException("Command JNE must have 1 argument not Null arguments.");
		
		if(command.getLeft().type() != ArgType.LABEL)
			throw new ParserException("Command JNE has invalid first argument");
		
		if (command.getRight().type() != ArgType.NONE)
			throw new ParserException("Command JNE has invalid second argument");
	}
	private void checkJltCommand(Command command) {
		if (command.getLeft() == null || command.getRight() == null)
			throw new ParserException("Command JLT must have 1 argument not Null arguments.");
		
		if(command.getLeft().type() != ArgType.LABEL)
			throw new ParserException("Command JLT has invalid first argument");
		
		if (command.getRight().type() != ArgType.NONE)
			throw new ParserException("Command JLT has invalid second argument");
	}
	private void checkJgtCommand(Command command) {
		if (command.getLeft() == null || command.getRight() == null)
			throw new ParserException("Command JGT must have 1 argument not Null arguments.");
		
		if(command.getLeft().type() != ArgType.LABEL)
			throw new ParserException("Command JGT has invalid first argument");
		
		if (command.getRight().type() != ArgType.NONE)
			throw new ParserException("Command JGT has invalid second argument");
	}
	
}