package com.kassmon.asm.checker;

import com.kassmon.asm.parser.statment.Eof;
import com.kassmon.asm.parser.statment.Label;
import com.kassmon.asm.parser.statment.Script;
import com.kassmon.asm.parser.statment.Statement;

import java.io.EOFException;

public class Checker{
	
	Script script;
	
	public Checker(Script script) {
		this.script = script;
	}
	
	private Boolean isValidScript() {
		for (int i = 0; i < script.getStatementCount(); i++) {
			if (script.getStatement(i) instanceof Eof) return true;
		}
		return false;
	}
	
	private boolean isValidLabel(Statement statement) {
		if (statement instanceof Label label){
			if (label.getName().length() > 0) return true;
		}
		return false;
	}
	
}
