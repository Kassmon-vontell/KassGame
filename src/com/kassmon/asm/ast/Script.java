package com.kassmon.asm.ast;

import com.kassmon.asm.ast.statment.Statement;

import java.util.ArrayList;

public class Script{
	
	private final ArrayList<Statement> statments = new ArrayList<>();
	
	public Script() {
	
	}
	
	public Script(Script script) {
		for(int i = 0; i < script.getStatementCount(); i++) {
			this.statments.add(script.getStatement(i));
		}
	}
	
	public void addStatement(Statement statement) {
		statments.add(statement);
	}
	
	public Statement getStatement(int index) {
		return statments.get(index);
	}
	
	public int getStatementCount() {
		return statments.size();
	}
	
}
