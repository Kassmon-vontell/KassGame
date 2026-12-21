package com.kassmon.asm.checker;

import com.kassmon.asm.ast.Script;
import com.kassmon.asm.ast.argument.ArgType;
import com.kassmon.asm.ast.statment.command.Command;
import com.kassmon.exceptions.ParserException;

import java.util.Objects;


public class Checker{
	
	Script script;
	
	public Checker(Script script) {
		this.script = script;
	}
	
	public void checkCommand(Command command) {
		switch (command.getType()) {
			
			case NOP -> {
				if (command.getLeft() == null && command.getRight() == null)
					throw new ParserException("Command NOP must have NONE arguments not Null arguments.");
				if (command.getLeft().type() != ArgType.NONE)
					throw new ParserException("Command NOP must have NONE argument not Null argument.");
				if (command.getRight().type() != ArgType.NONE)
					throw new ParserException("Command NOP must have NONE argument not Null argument.");
			}
			
			case ADD -> {
				if (command.getLeft() == null || command.getRight() == null)
					throw new ParserException("Command ADD must have 2 arguments not Null arguments.");
				
				if((command.getLeft().type()) != ArgType.REGISTER)
					throw new ParserException("Command ADD has invalid first argument");
				
				switch (command.getRight().type()){
					case REGISTER, INTEGER, HEX -> {}
					default -> {
						throw new ParserException("Command ADD has invalid second argument");
					}
				}
				
			}
			case SUB -> {
				if(command.getLeft() == null || command.getRight() == null)
					throw new ParserException("Command SUB must have 2 arguments not Null arguments.");
				
				if((command.getLeft().type()) != ArgType.REGISTER)
					throw new ParserException("Command SUB has invalid first argument");
				
				switch(command.getRight().type()){
					case REGISTER, INTEGER, HEX -> {
					}
					default -> {
						throw new ParserException("Command SUB has invalid second argument");
					}
				}
			}
			case MUL -> {
				if(command.getLeft() == null || command.getRight() == null)
					throw new ParserException("Command MUL must have 2 arguments not Null arguments.");
				
				if((command.getLeft().type()) != ArgType.REGISTER)
					throw new ParserException("Command MUL has invalid first argument");
				
				switch(command.getRight().type()){
					case REGISTER, INTEGER, HEX -> {
					}
					default -> {
						throw new ParserException("Command MUL has invalid second argument");
					}
				}
			}
			case DIV -> {
				if(command.getLeft() == null || command.getRight() == null)
					throw new ParserException("Command DIV must have 2 arguments not Null arguments.");
				
				if((command.getLeft().type()) != ArgType.REGISTER)
					throw new ParserException("Command DIV has invalid first argument");
				
				switch(command.getRight().type()){
					case REGISTER, INTEGER, HEX -> {
					}
					default -> {
						throw new ParserException("Command DIV has invalid second argument");
					}
				}
			}
			case MOD -> {
				if(command.getLeft() == null || command.getRight() == null)
					throw new ParserException("Command MOD must have 2 arguments not Null arguments.");
				
				if((command.getLeft().type()) != ArgType.REGISTER)
					throw new ParserException("Command MOD has invalid first argument");
				
				switch(command.getRight().type()){
					case REGISTER, INTEGER, HEX -> {
					}
					default -> {
						throw new ParserException("Command MOD has invalid second argument");
					}
				}
			}
			
			case NOT -> {
				if(command.getLeft() == null || command.getRight() == null)
					throw new ParserException("Command NOT must have 2 arguments not Null arguments.");
				if (command.getLeft().type() != ArgType.REGISTER)
					throw new ParserException("Command NOT has invalid first argument");
				if (command.getRight().type() != ArgType.NONE)
					throw new ParserException("Command NOT has invalid second argument");
			}
			case OR -> {}
			case AND -> {}
			case XOR -> {}
			
			case JMP -> {}
			case LOAD -> {}
			case STORE -> {}
			case MOV -> {}
			
			case CMP -> {}
			case JEQ -> {}
			case JNE -> {}
			case JLT -> {}
			case JGT -> {}
			
			case EOF -> {}
		}
	}
	
}
