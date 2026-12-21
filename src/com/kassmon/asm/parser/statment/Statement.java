package com.kassmon.asm.parser.statment;

public abstract class Statement{
	
	protected int line;
	
	protected Statement(int line) {
		this.line = line;
	}
	
	public int getLine() {
		return line;
	}
	
}
