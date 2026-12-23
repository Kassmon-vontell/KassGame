package com.kassmon.asm.ast;

import com.kassmon.asm.ast.statment.Statement;
import com.kassmon.asm.ast.statment.info.Eof;

import java.util.ArrayList;

@SuppressWarnings("unused")
public class Script{
	
	private final ArrayList<Statement> statements = new ArrayList<>();
	
	public Script() {}
	
	public void loadInPremadeScriptInFront(Script script) {
		ArrayList<Statement> statements = new ArrayList<>();
		for (int i = 0; i < script.getStatementCount(); i++) {
			Statement statement = script.getStatement(i);
			if (statement instanceof Eof) continue;
			statements.add(statement);
		}
		statements.addAll(this.statements);
		this.statements.clear();
		this.statements.addAll(statements);
	}
	
	public void loadInPremadeScriptAtEnd(Script script) {
		for (Statement statement: this.statements){
			if (statement instanceof Eof eof) statements.remove(eof);
		}
		for (int i = 0; i < script.getStatementCount(); i++) {
			Statement statement = script.getStatement(i);
			this.statements.add(statement);
		}
	}
	
	public void addStatement(Statement statement) {
		statements.add(statement);
	}
	
	public Statement getStatement(int index) {
		return statements.get(index);
	}
	
	public int getStatementCount() {
		return statements.size();
	}
	
}
